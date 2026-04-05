package onetoone.Chats;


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

    @MessageMapping("/chat.send")
    public void sendMessage(chatMessage mess){
        mess.setTimeStamp(LocalDateTime.now());
        chatMessageRepository.save(mess);
        RoomType type = mess.getRoomType();
        String path = "";
        switch(type){
            case GLOBAL:
                path = "/topic/chat.global";
                break;
            case EVENT:
                path = "/topic/chat.event." + mess.getRoomId();
                break;
            case ORG:
                path = "/topic/chat.org." + mess.getRoomId();
                break;
        }

        messagingTemplate.convertAndSend(path, mess);
    }

    @GetMapping("/chat/history")
    public List<chatMessage> getHistory(@RequestParam RoomType roomType, @RequestParam(required = false) Long roomId){
        List<chatMessage> hist = chatMessageRepository.findByRoomTypeAndRoomIdOrderByTimeStampAsc(roomType, roomId);
        return hist;
    }

    @PatchMapping("/chat/pin/{messageId}")
    public ResponseEntity<Void> pinMessage(@PathVariable Long messageId){
        chatMessage cm = chatMessageRepository.findById(messageId).orElse(null);
        if(cm == null){
            return ResponseEntity.notFound().build();
        }
        cm.setPinned(true);
        chatMessageRepository.save(cm);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/chat/unpin/{messageId}")
    public ResponseEntity<Void> unpinMessage(@PathVariable Long messageId){
        chatMessage cm = chatMessageRepository.findById(messageId).orElse(null);
        if(cm == null){
            return ResponseEntity.notFound().build();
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
