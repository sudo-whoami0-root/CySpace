package com.example.app.network;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import android.content.Context;
import org.json.JSONObject;
import com.android.volley.toolbox.JsonArrayRequest;
import org.json.JSONArray;
public class APIHandler {
    private static final String BASE_URL = AppConfig.BASE_URL;
    private final RequestQueue queue;

    public APIHandler(Context context) {
        queue = Volley.newRequestQueue(context);
    }

    /* ACCOUNT API HANDLING */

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

    public void deleteByCredentials(String username, String password, Response.Listener<String> onSuccess, Response.ErrorListener onError) {
        String url = BASE_URL + "?username=" + username + "&password=" + password;
        StringRequest request = new StringRequest(Request.Method.DELETE, url, onSuccess, onError);
        queue.add(request);
    }

    //FETCH
    public void fetch(int id, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        String url = BASE_URL + "/" + id;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, onSuccess, onError);
        queue.add(request);
    }

    /* EVENTS API HANDLING */

    public void getEvents(Response.Listener<JSONArray> onSuccess,
                          Response.ErrorListener onError) {
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET,
                AppConfig.EVENTS_URL, null, onSuccess, onError);
        queue.add(request);
    }

    public void createEvent(JSONObject body, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, AppConfig.EVENTS_URL, body, onSuccess, onError);
        queue.add(request);
    }

    public void deleteEvent(int eventId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, AppConfig.EVENTS_URL + "/" + eventId, null, onSuccess, onError);
        queue.add(request);
    }

    public void updateEvent(int eventId, JSONObject body,
                            Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT,
                AppConfig.EVENTS_URL + "/" + eventId, body, onSuccess, onError);
        queue.add(request);
    }

    public void rsvpToEvent(int eventId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, AppConfig.EVENTS_URL + "/" + eventId + "/rsvp", null, onSuccess, onError);
        queue.add(request);
    }

    public void removeRsvp(int eventId, Response.Listener<JSONObject> onSuccess, Response.ErrorListener onError) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, AppConfig.EVENTS_URL + "/" + eventId + "/rsvp", null, onSuccess, onError);
        queue.add(request);
    }
}
