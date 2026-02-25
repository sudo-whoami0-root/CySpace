package onetoone.Email;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

    // Create a table for delete tokens
    @Entity
    public class DeleteToken{
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)

        private long id; // Primary key for token

        private int userId; // The users id

        private String token; // The token to confirm deletion

        private long expireSysoTime; // Time which id expires via system time

        public DeleteToken(){}

        public DeleteToken(int userId, String token, long expireSysoTime){
            this.userId = userId;
            this.token = token;
            this.expireSysoTime = expireSysoTime;
        }

// getter and setter methods
        public Long getId() { return id; }
        public int getUserId() { return userId; }
        public String getToken() { return token; }
        public long getTimeExpiration() { return expireSysoTime; }

        public void setId(Long id) { this.id = id; }
        public void setUserId(int userId) { this.userId = userId; }
        public void setToken(String token) { this.token = token; }
        public void setTimeExpiration(long expireSysoTime) { this.expireSysoTime = expireSysoTime; }

    }

