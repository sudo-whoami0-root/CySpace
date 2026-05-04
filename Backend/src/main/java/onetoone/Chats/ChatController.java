package onetoone.Chats;


import org.springframework.core.io.Resource;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;

import java.time.LocalDate;


@RestController
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${upload.dir:uploads}")
    private String uploadDir;

    @MessageMapping("/chat.send")
    public void sendMessage(chatMessage mess){
        if(mess.getSender() == null){return;}
        User sender = userRepository.findById(mess.getSender().getId());

        if(sender == null){return; }
        mess.setSender(sender);
        mess.setTimeStamp(LocalDateTime.now());
        chatMessageRepository.save(mess);
        broadcastChatStats();
        RoomType type = mess.getRoomType();
        String path = switch (type) {
            case GLOBAL -> "/topic/chat.global";
            case EVENT -> "/topic/chat.event." + mess.getRoomId();
            case ORG -> "/topic/chat.org." + mess.getRoomId();
        };

        messagingTemplate.convertAndSend(path, mess);
    }

    @PostMapping("/chat/upload")
    public ResponseEntity<Map<String,String>> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        File dir = new File(uploadDir);
        if(!dir.exists()) dir.mkdirs();

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, filename);
        Files.copy(file.getInputStream(), filePath);

        String url = "/chat/uploads/" + filename;
        return ResponseEntity.ok(Map.of("url", url));
    }


    @GetMapping("/chat/uploads/{filename}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) throws IOException{
        Path filePath = Paths.get(uploadDir, filename);
        Resource resource = new UrlResource(filePath.toUri());

        if(!resource.exists()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, Files.probeContentType(filePath))
                .body(resource);
    }






    @DeleteMapping("/chat/{chatId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long chatId, @RequestParam int studentId){
        chatMessage cm = chatMessageRepository.findById(chatId).orElse(null);
        User currUser = userRepository.findById(studentId);
        if(cm == null){
            return ResponseEntity.notFound().build();
        }

        if(currUser == null){return ResponseEntity.notFound().build();}

        if(cm.getSender() == null || !cm.getSender().getUsername().equals(currUser.getUsername())){return ResponseEntity.status(403).build();}

        chatMessageRepository.delete(cm);
        broadcastChatStats();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/chat/history")
    public List<chatMessage> getHistory(@RequestParam RoomType roomType, @RequestParam(required = false) Long roomId){
        List<chatMessage> hist = chatMessageRepository.findByRoomTypeAndRoomIdOrderByTimeStampAsc(roomType, roomId);
        return hist;
    }

    @PatchMapping("/chat/pin/{messageId}")
    public ResponseEntity<Void> pinMessage(@PathVariable Long messageId, @RequestParam int studentId){
        chatMessage cm = chatMessageRepository.findById(messageId).orElse(null);
        User currUser = userRepository.findById(studentId);
        if(cm == null){
            return ResponseEntity.notFound().build();
        }

        if(currUser == null){return ResponseEntity.notFound().build();}

        if(cm.getSender() == null || !cm.getSender().getUsername().equals(currUser.getUsername())){return ResponseEntity.status(403).build();}

        cm.setPinned(true);
        chatMessageRepository.save(cm);
        broadcastChatStats();
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/chat/unpin/{messageId}")
    public ResponseEntity<Void> unpinMessage(@PathVariable Long messageId,@RequestParam int studentId){
        chatMessage cm = chatMessageRepository.findById(messageId).orElse(null);
        User currUser = userRepository.findById(studentId);
        if(cm == null){
            return ResponseEntity.notFound().build();
        }

        if(currUser == null){return ResponseEntity.notFound().build();}

        if(cm.getSender() == null || !cm.getSender().getUsername().equals(currUser.getUsername())){
            return ResponseEntity.status(403).build();
        }

        cm.setPinned(false);
        chatMessageRepository.save(cm);
        broadcastChatStats();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/chat/pinned")
    public List<chatMessage> getPinned(@RequestParam RoomType roomType, @RequestParam(required = false) Long roomId){
        List<chatMessage> pin = chatMessageRepository.findByRoomTypeAndRoomIdAndIsPinnedTrue(roomType, roomId);
        return pin;
    }




    @GetMapping("/chat/stats/today")
    public ChatStatsDTO getTodayStats(){
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        return buildChatStats("today", start, end, "hour");
    }

    @GetMapping("/chat/stats/last12hours")
    public ChatStatsDTO getLast12HoursStats(){
        LocalDateTime start = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .minusHours(11);

        LocalDateTime end = start.plusHours(12);

        return buildChatStats("last12hours", start, end, "hour");
    }

    @GetMapping("/chat/stats/week")
    public ChatStatsDTO getWeekStats(){
        LocalDateTime start = LocalDate.now().minusDays(6).atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();

        return buildChatStats("week", start, end, "day");
    }




    //helper methods

    private ChatStatsDTO buildChatStats(String range, LocalDateTime start, LocalDateTime end, String bucketType){
        List<chatMessage> messages = chatMessageRepository.findByTimeStampBetweenOrderByTimeStampAsc(start, end);

        return new ChatStatsDTO(
                range,
                start,
                end,
                countMessages(messages, null),
                countMessages(messages, RoomType.GLOBAL),
                countMessages(messages, RoomType.EVENT),
                countMessages(messages, RoomType.ORG),
                countUniqueSenders(messages),
                countPinned(messages),
                buildBuckets(messages, start, end, bucketType)
        );
    }

    private List<ChatStatsBucketsDTO> buildBuckets(List<chatMessage> messages,
                                                  LocalDateTime start,
                                                  LocalDateTime end,
                                                  String bucketType){
        List<ChatStatsBucketsDTO> buckets = new ArrayList<>();
        LocalDateTime bucketStart = start;

        while(bucketStart.isBefore(end)){
            LocalDateTime bucketEnd;

            if(bucketType.equals("day")){
                bucketEnd = bucketStart.plusDays(1);
            }
            else{
                bucketEnd = bucketStart.plusHours(1);
            }

            if(bucketEnd.isAfter(end)){
                bucketEnd = end;
            }

            List<chatMessage> bucketMessages = new ArrayList<>();

            for(chatMessage mess : messages){
                if(isInRange(mess.getTimeStamp(), bucketStart, bucketEnd)){
                    bucketMessages.add(mess);
                }
            }

            String label;

            if(bucketType.equals("day")){
                label = bucketStart.toLocalDate().toString();
            }
            else{
                label = bucketStart.getHour() + ":00";
            }

            buckets.add(new ChatStatsBucketsDTO(
                    label,
                    bucketStart,
                    bucketEnd,
                    countMessages(bucketMessages, null),
                    countMessages(bucketMessages, RoomType.GLOBAL),
                    countMessages(bucketMessages, RoomType.EVENT),
                    countMessages(bucketMessages, RoomType.ORG),
                    countUniqueSenders(bucketMessages),
                    countPinned(bucketMessages)
            ));

            bucketStart = bucketEnd;
        }

        return buckets;
    }

    private boolean isInRange(LocalDateTime time, LocalDateTime start, LocalDateTime end){
        return time != null && !time.isBefore(start) && time.isBefore(end);
    }

    private long countMessages(List<chatMessage> messages, RoomType roomType){
        long count = 0;

        for(chatMessage mess : messages){
            if(roomType == null || mess.getRoomType() == roomType){
                count++;
            }
        }

        return count;
    }

    private long countPinned(List<chatMessage> messages){
        long count = 0;

        for(chatMessage mess : messages){
            if(mess.isPinned()){
                count++;
            }
        }

        return count;
    }

    private long countUniqueSenders(List<chatMessage> messages){
        Set<Integer> senderIds = new HashSet<>();

        for(chatMessage mess : messages){
            if(mess.getSender() != null){
                senderIds.add(mess.getSender().getId());
            }
        }

        return senderIds.size();
    }

    @GetMapping("/chat/stats/dashboard")
    public ChatStatsDashboardDTO getDashboardStats(){
        return buildDashboardStats();
    }

    @GetMapping("/chat/stats/users/{userId}/today")
    public UserChatStatsDTO getUserTodayStats(@PathVariable int userId){
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        return buildUserChatStats(userId, "today", start, end, "hour");
    }

    @GetMapping("/chat/stats/users/{userId}/last12hours")
    public UserChatStatsDTO getUserLast12HoursStats(@PathVariable int userId){
        LocalDateTime start = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .minusHours(11);

        LocalDateTime end = start.plusHours(12);

        return buildUserChatStats(userId, "last12hours", start, end, "hour");
    }

    @GetMapping("/chat/stats/users/{userId}/week")
    public UserChatStatsDTO getUserWeekStats(@PathVariable int userId){
        LocalDateTime start = LocalDate.now().minusDays(6).atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();

        return buildUserChatStats(userId, "week", start, end, "day");
    }



    //helpers

    private ChatStatsDashboardDTO buildDashboardStats(){
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);

        LocalDateTime last12Start = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0)
                .minusHours(11);

        LocalDateTime last12End = last12Start.plusHours(12);

        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        LocalDateTime weekEnd = LocalDate.now().plusDays(1).atStartOfDay();

        return new ChatStatsDashboardDTO(
                buildChatStats("today", todayStart, todayEnd, "hour"),
                buildChatStats("last12hours", last12Start, last12End, "hour"),
                buildChatStats("week", weekStart, weekEnd, "day")
        );
    }


    private UserChatStatsDTO buildUserChatStats(int userId,
                                                String range,
                                                LocalDateTime start,
                                                LocalDateTime end,
                                                String bucketType){
        List<chatMessage> allMessages = chatMessageRepository.findByTimeStampBetweenOrderByTimeStampAsc(start, end);
        List<chatMessage> userMessages = filterMessagesByUser(allMessages, userId);

        return new UserChatStatsDTO(
                userId,
                range,
                start,
                end,
                countMessages(userMessages, null),
                countMessages(userMessages, RoomType.GLOBAL),
                countMessages(userMessages, RoomType.EVENT),
                countMessages(userMessages, RoomType.ORG),
                countPinned(userMessages),
                buildUserBuckets(userMessages, start, end, bucketType)
        );
    }

    private List<UserChatStatsBucketDTO> buildUserBuckets(List<chatMessage> messages,
                                                          LocalDateTime start,
                                                          LocalDateTime end,
                                                          String bucketType){
        List<UserChatStatsBucketDTO> buckets = new ArrayList<>();
        LocalDateTime bucketStart = start;

        while(bucketStart.isBefore(end)){
            LocalDateTime bucketEnd;

            if(bucketType.equals("day")){
                bucketEnd = bucketStart.plusDays(1);
            }
            else{
                bucketEnd = bucketStart.plusHours(1);
            }

            if(bucketEnd.isAfter(end)){
                bucketEnd = end;
            }

            List<chatMessage> bucketMessages = new ArrayList<>();

            for(chatMessage mess : messages){
                if(isInRange(mess.getTimeStamp(), bucketStart, bucketEnd)){
                    bucketMessages.add(mess);
                }
            }

            String label;

            if(bucketType.equals("day")){
                label = bucketStart.toLocalDate().toString();
            }
            else{
                label = bucketStart.getHour() + ":00";
            }

            buckets.add(new UserChatStatsBucketDTO(
                    label,
                    bucketStart,
                    bucketEnd,
                    countMessages(bucketMessages, null),
                    countMessages(bucketMessages, RoomType.GLOBAL),
                    countMessages(bucketMessages, RoomType.EVENT),
                    countMessages(bucketMessages, RoomType.ORG),
                    countPinned(bucketMessages)
            ));

            bucketStart = bucketEnd;
        }

        return buckets;
    }

    private List<chatMessage> filterMessagesByUser(List<chatMessage> messages, int userId){
        List<chatMessage> userMessages = new ArrayList<>();

        for(chatMessage mess : messages){
            if(mess.getSender() != null && mess.getSender().getId() == userId){
                userMessages.add(mess);
            }
        }

        return userMessages;
    }

    private void broadcastChatStats(){
        messagingTemplate.convertAndSend("/topic/chat.stats", buildDashboardStats());
    }
}
