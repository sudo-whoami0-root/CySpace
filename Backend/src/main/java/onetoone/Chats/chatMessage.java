package onetoone.Chats;
import jakarta.persistence.*;
import onetoone.Users.User;

import java.time.LocalDateTime;

@Entity
@Table(name="chat_messages")
public class chatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="chatId")
    private long chatId;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User sender;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RoomType roomType;

    @Column(nullable = false)
    private Long roomID;

    @Column(nullable = false)
    private LocalDateTime timeStamp;





}
