package onetoone.Chats;


import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @MessageMapping("/chat.send")
    public void sendMessage(chatMessage mess){
        if(mess.getSender() == null){return;}
        User sender = userRepository.findById(mess.getSender().getId());

        if(sender == null){return; }
        mess.setSender(sender);
        mess.setTimeStamp(LocalDateTime.now());
        chatMessageRepository.save(mess);
        RoomType type = mess.getRoomType();
        String path = switch (type) {
            case GLOBAL -> "/topic/chat.global";
            case EVENT -> "/topic/chat.event." + mess.getRoomId();
            case ORG -> "/topic/chat.org." + mess.getRoomId();
        };

        messagingTemplate.convertAndSend(path, mess);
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
        return ResponseEntity.ok().build();
    }

    @GetMapping("/chat/pinned")
    public List<chatMessage> getPinned(@RequestParam RoomType roomType, @RequestParam(required = false) Long roomId){
        List<chatMessage> pin = chatMessageRepository.findByRoomTypeAndRoomIdAndIsPinnedTrue(roomType, roomId);
        return pin;
    }



}
