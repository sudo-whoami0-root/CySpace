package com.example.app.network;


import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import android.content.Context;
import android.util.Log;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;
import org.json.JSONObject;
import com.android.volley.toolbox.JsonArrayRequest;
import org.json.JSONArray;
public class APIHandler {
    private static final String BASE_URL = AppConfig.BASE_URL;
    private final RequestQueue queue;

    public APIHandler(Context context) {
        queue = Volley.newRequestQueue(context);
    }

    //CREATE
    public void create(JSONObject body, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, BASE_URL, body, onSuccess, onError);
        queue.add(request);
    }

    //READ / login
    public void login(String username, String password, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = BASE_URL + "/search?username=" + username + "&password=" + password;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    //UPDATE
    public void update(int id, JSONObject body, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, BASE_URL + "/" + id, body, onSuccess, onError);
        queue.add(request);
    }

    //DELETE
    public void delete(int id, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, BASE_URL + "/" + id, null, onSuccess, onError);
        queue.add(request);
    }

   //FETCH
    public void fetch(int id, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = BASE_URL + "/" + id;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    /* EVENTS API HANDLING */

    public void getIsuEvents(Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET,
                "https://events.iastate.edu/api/events", null, onSuccess, onError);
        queue.add(request);
    }

    public void getEvents(Response.Listener<JSONArray> onSuccess,
                          Response.ErrorListener onError) {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET,
                AppConfig.EVENTS_URL, null, onSuccess, onError);
        // Avoid Volley serving a stale list right after a create/update/delete.
        request.setShouldCache(false);
        queue.add(request);
    }

    public void getEvent(int eventId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, AppConfig.EVENTS_URL + "/" + eventId, null, onSuccess, onError);
        queue.add(request);
    }

    public void createEvent(int studentId, JSONObject body, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.EVENTS_URL + "/users/" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body, onSuccess, onError);
        queue.add(request);
    }

    public void deleteEvent(int eventId, int requesterId,
                            Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.EVENTS_URL + "/" + eventId + "?requesterId=" + requesterId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void updateEvent(int eventId, int requesterId, JSONObject body,
                            Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.EVENTS_URL + "/" + eventId + "?requesterId=" + requesterId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void rsvpToEvent(int studentId, int eventId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/rsvp/" + studentId + "/" + eventId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, null, onSuccess, onError);
        queue.add(request);
    }

    public void rsvpToIsuEvent(int studentId, org.json.JSONObject body,
                               Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/rsvp/isu/" + studentId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body, onSuccess, onError);
        queue.add(request);
    }

    public void getUserRsvps(int studentId, Response.Listener<org.json.JSONArray> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/rsvp/user/" + studentId;
        com.android.volley.toolbox.JsonArrayRequest request = new com.android.volley.toolbox.JsonArrayRequest(
                Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    public void removeRsvp(int studentId, int eventId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/rsvp/" + studentId + "/" + eventId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, null, onSuccess, onError);
        queue.add(request);
    }
    public void deleteRequestByCredentials (String username, Response.Listener<String> onSuccess, Response.ErrorListener onError){
        String encoded = URLEncoder.encode(username, StandardCharsets.UTF_8);
        String url = BASE_URL + "/delete/request?username=" + encoded;
        StringRequest request = new StringRequest(Request.Method.POST, url, onSuccess, onError);
        request.setRetryPolicy(new DefaultRetryPolicy(
                15000,  //15 seconds
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        queue.add(request);
    }

    public void deleteConfirmByCredentials (String token, Response.Listener<String> onSuccess, Response.ErrorListener onError){
        String encoded = URLEncoder.encode(token, StandardCharsets.UTF_8);
        String url = BASE_URL + "/delete/confirm?token=" + encoded;
        StringRequest request = new StringRequest(Request.Method.POST, url, onSuccess, onError);
        queue.add(request);
    }

    public void getOrganizations(Response.Listener<JSONArray> listener, Response.ErrorListener errorListener) {
        String url = AppConfig.ORGANIZATIONS_URL;
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, listener, errorListener);
        queue.add(request);
    }

    public void createOrganization(JSONObject body, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, AppConfig.ORGANIZATIONS_URL, body, onSuccess, onError);
        queue.add(request);
    }

    public void deleteOrganization(String orgId, int requesterId, Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "?requesterId=" + requesterId;
        StringRequest request = new StringRequest(Request.Method.DELETE, url, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void updateOrganization(String orgId, int requesterId, JSONObject body,
                                   Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "?requesterId=" + requesterId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void getAllUsers(Response.Listener<JSONArray> onSuccess, Response.ErrorListener onError) {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, BASE_URL, null, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void getOrganizationRoles(long orgId, Response.Listener<JSONArray> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "/roles";
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void addOrgStaff(long orgId, int requesterId, int staffUserId,
                            Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "/staff"
                + "?requesterId=" + requesterId + "&staffUserId=" + staffUserId;
        StringRequest request = new StringRequest(Request.Method.POST, url, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void removeOrgStaff(long orgId, int staffUserId, int requesterId,
                               Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "/staff/" + staffUserId
                + "?requesterId=" + requesterId;
        StringRequest request = new StringRequest(Request.Method.DELETE, url, onSuccess, onError);
        request.setShouldCache(false);
        queue.add(request);
    }

    public void joinOrganization(String orgId, int userId, Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "/join?userId=" + userId;
        StringRequest request = new StringRequest(Request.Method.POST, url, onSuccess, onError);
        queue.add(request);
    }

    public void leaveOrganization(String orgId, int userId, Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.ORGANIZATIONS_URL + "/" + orgId + "/leave?userId=" + userId;
        StringRequest request = new StringRequest(Request.Method.DELETE, url, onSuccess, onError);
        queue.add(request);
    }

    public void getProfile(int userId, int viewerUserId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.PROFILES_URL + "/" + userId + "?viewerUserId=" + viewerUserId;
        Log.d("API URL", url);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    public void createProfile(int userId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.PROFILES_URL + "/" + userId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, null, onSuccess, onError);
        queue.add(request);
    }

    public void updateProfile(int userId, JSONObject body, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.PROFILES_URL + "/" + userId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body, onSuccess, onError);
        queue.add(request);
    }

    public void getTrendingEvents(Response.Listener<JSONArray> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.EVENTS_URL + "/trending";
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    /* CHAT — PIN / UNPIN / PINNED LIST */

    public void pinChatMessage(long messageId, int studentId,
                               Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/chat/pin/" + messageId + "?studentId=" + studentId;
        StringRequest request = new StringRequest(Request.Method.PATCH, url, onSuccess, onError);
        queue.add(request);
    }

    public void unpinChatMessage(long messageId, int studentId,
                                 Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/chat/unpin/" + messageId + "?studentId=" + studentId;
        StringRequest request = new StringRequest(Request.Method.PATCH, url, onSuccess, onError);
        queue.add(request);
    }

    public void getPinnedMessages(String roomType, Long roomId,
                                  Response.Listener<JSONArray> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/chat/pinned?roomType=" + roomType;
        if (roomId != null) url += "&roomId=" + roomId;
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    public void getChatStatsToday(Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/chat/stats/today";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    /* CYBORG AI CHAT */

    public void cyborgChat(String message, int studentId,
                           Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = AppConfig.CHAT_BASE_URL + "/api/ai/chat";
        JSONObject body = new JSONObject();
        try {
            body.put("message", message);
            body.put("studentId", String.valueOf(studentId));
        } catch (org.json.JSONException e) {
            onError.onErrorResponse(new com.android.volley.VolleyError(e));
            return;
        }
        final byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
        StringRequest request = new StringRequest(Request.Method.POST, url, onSuccess, onError) {
            @Override public byte[] getBody() { return payload; }
            @Override public String getBodyContentType() { return "application/json; charset=utf-8"; }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(
                30000, // 30s — Gemini calls can take a few seconds
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        queue.add(request);
    }
}

