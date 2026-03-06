package onetoone.Email;

import jakarta.persistence.*;

// Create a table for delete tokens with columns for the token(pK) and user_id (fk)
    @Entity
    @Table(
            name = "delete_token",
uniqueConstraints  = {
@UniqueConstraint(columnNames = "user_id"),
@UniqueConstraint(columnNames = "token")
}
    )
    public class DeleteToken{
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)

        private long id; // Primary key for tokenF
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private onetoone.Users.User user;

    @Column(nullable= false, unique = true)
        private String token; // The token to confirm deletion
    @Column(name = "expire_syso_time")
    private long expireSysoTime; // Time which id expires via system time

        public DeleteToken(){}

        public DeleteToken(onetoone.Users.User user, String token, long expireSysoTime){
            this.user = user;
            this.token = token;
            this.expireSysoTime = expireSysoTime;
        }

// getter and setter methods
        public Long getId() { return id; }
        public onetoone.Users.User getUser() { return user; }
        public String getToken() { return token; }
        public long getTimeExpiration() { return expireSysoTime; }

        public void setId(Long id) { this.id = id; }
        public void setUserId(onetoone.Users.User user) { this.user = user; }
        public void setToken(String token) { this.token = token; }
        public void setTimeExpiration(long expireSysoTime) { this.expireSysoTime = expireSysoTime; }

    }

