//package com.example.app.chat;
//
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.List;
//import java.util.Locale;
//
///** Static demo messages shown when the backend is unreachable. */
//public class MockChatData {
//
//    public static List<ChatMessage> getGlobalMessages() {
//        List<ChatMessage> list = new ArrayList<>();
//        long now = System.currentTimeMillis();
//
//        list.add(make("jess",  "Jess",  "L.", "the library 4th floor silent section is NOT silent rn someone is on a full call 😭",                now - 25 * 60_000L, "✨", 19, "🥞", 12));
//        list.add(make("alex",  "Alex",  "K.", "need a sub for intramural bball tmrw @ 6 pls im begging literally anyone",                          now - 18 * 60_000L, "🏀", 4,  "👀", 7));
//        list.add(make("em",    "Em",    "R.", "PARTY AT THE HOUSE TONIGHT no plus ones this time pls we literally broke the floor last week",       now - 12 * 60_000L, "🎉", 31, "😈", 15));
//        list.add(make("mike",  "Mike",  "T.", "the dining hall just dropped a new chicken sandwich and its actually insane go rn before they run out", now - 5 * 60_000L, "🔥", 22, "🏃", 11));
//        list.add(make("sarah", "Sarah", "M.", "anyone down for a study sesh at parks?? finals r literally gonna end me rn",                         now -  2 * 60_000L, "😭", 14, "💀", 8));
//
//        return list;
//    }
//
//    public static List<ChatMessage> getEventMessages(String eventName) {
//        List<ChatMessage> list = new ArrayList<>();
//        long now = System.currentTimeMillis();
//
//        list.add(make("riley", "Riley", "B.", "yo is the " + eventName + " still happening or did they move the location again", now - 30 * 60_000L, "👀", 6,  "😭", 3));
//        list.add(make("cam",   "Cam",   "V.", "it's still on i just checked the email",                                         now - 22 * 60_000L, "🙌", 11, "✅", 9));
//        list.add(make("nadia", "Nadia", "S.", "does anyone know if parking is included or do we have to pay",                    now - 10 * 60_000L, "🅿️", 2,  "😩", 5));
//        list.add(make("riley", "Riley", "B.", "free parking in lot 63 i think someone posted it in the gc",                     now -  4 * 60_000L, "🔥", 8,  "❤️", 4));
//
//        return list;
//    }
//
//    public static List<ChatMessage> getClubMessages(String clubName) {
//        List<ChatMessage> list = new ArrayList<>();
//        long now = System.currentTimeMillis();
//
//        list.add(make("theo",  "Theo",  "A.", clubName + " meeting is moved to Thursday this week, same room",  now - 45 * 60_000L, "👍", 7,  "📅", 3));
//        list.add(make("priya", "Priya", "N.", "thanks for the heads up, will the slides be posted after?",       now - 38 * 60_000L, "🙏", 4,  null, 0));
//        list.add(make("theo",  "Theo",  "A.", "yeah i'll send them out in the newsletter",                       now - 35 * 60_000L, "✨", 6,  null, 0));
//        list.add(make("marco", "Marco", "D.", "anyone bringing snacks or are we doing the vending machine run again lol", now - 8 * 60_000L, "🍕", 12, "😂", 9));
//
//        return list;
//    }
//
//    // ── helpers ───────────────────────────────────────────────────────────────
//
//    private static ChatMessage make(String username, String firstName, String lastName,
//                                    String message, long epochMs,
//                                    String emoji1, int count1, String emoji2, int count2) {
//        ChatMessage msg = new ChatMessage();
//
//        ChatMessage.Sender sender = new ChatMessage.Sender();
//        sender.setUsername(username);
//        sender.setFirstName(firstName);
//        sender.setLastName(lastName);
//        msg.setSender(sender);
//
//        msg.setMessage(message);
//        msg.setTimeStamp(toIso(epochMs));
//        msg.setOwn(false);
//
//        List<ChatMessage.Reaction> reactions = new ArrayList<>();
//        if (emoji1 != null) reactions.add(new ChatMessage.Reaction(emoji1, count1));
//        if (emoji2 != null) reactions.add(new ChatMessage.Reaction(emoji2, count2));
//        msg.setReactions(reactions);
//
//        return msg;
//    }
//
//    private static String toIso(long epochMs) {
//        Calendar c = Calendar.getInstance();
//        c.setTimeInMillis(epochMs);
//        return String.format(Locale.US, "%04d-%02d-%02dT%02d:%02d:%02d",
//                c.get(Calendar.YEAR),
//                c.get(Calendar.MONTH) + 1,
//                c.get(Calendar.DAY_OF_MONTH),
//                c.get(Calendar.HOUR_OF_DAY),
//                c.get(Calendar.MINUTE),
//                c.get(Calendar.SECOND));
//    }
//}
