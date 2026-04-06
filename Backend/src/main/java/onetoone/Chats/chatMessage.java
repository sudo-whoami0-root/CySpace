package onetoone.Chats;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import onetoone.Users.User;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="chat_messages")
public class chatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="chatId")
    private long chatId;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = true)
    private User sender;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RoomType roomType;

    @Column(name="room_id")
    private Long roomId;

    @Column(nullable = false)
    private LocalDateTime timeStamp;

    @Column(nullable = false)
    private boolean isPinned = false;





}
