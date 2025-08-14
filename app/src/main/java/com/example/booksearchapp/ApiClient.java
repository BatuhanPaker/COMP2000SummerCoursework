package com.example.booksearchapp;

import android.os.Handler;
import android.os.Looper;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiClient {
    private static ApiClient INSTANCE;
    private final OkHttpClient client = new OkHttpClient();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Gson gson = new Gson();

    // Pick whichever works on your network
    private String baseUrl = "http://10.240.72.69/comp2000/library";
    public void setBaseUrl(String url) { baseUrl = url; }

    private ApiClient() {}
    public static synchronized ApiClient get() {
        if (INSTANCE == null) INSTANCE = new ApiClient();
        return INSTANCE;
    }

    public interface CB<T> { void ok(T data); void err(String message); }

    // Issued books(member)
    public void getIssuedBooks(String username, CB<List<BookIssue>> cb) {
        String url = baseUrl + "/books/" + username;
        Request req = new Request.Builder().url(url).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { postErr(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String body = res.body() != null ? res.body().string() : "[]";
                Type listType = new TypeToken<List<BookIssue>>(){}.getType();
                List<BookIssue> items = gson.fromJson(body, listType);
                postOk(cb, items);
            }
        });
    }

    // Member creates a request
    public void bookBook(String username, String bookTitle, String issueDate, String returnDate, CB<String> cb) {
        String url = baseUrl + "/books";
        String json = String.format(
                "{\"username\":\"%s\",\"book_title\":\"%s\",\"issue_date\":\"%s\",\"return_date\":\"%s\"}",
                username, bookTitle, issueDate, returnDate
        );
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request req = new Request.Builder().url(url).post(body).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { postErr(cb, e.getMessage()); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String msg = res.body() != null ? res.body().string() : "";
                if (res.isSuccessful()) postOk(cb, msg.isEmpty() ? "OK" : msg);
                else postErr(cb, msg.isEmpty() ? ("HTTP " + res.code()) : msg);
            }
        });
    }

    //  Members
    public void getMemberProfile(String username, CB<Member> cb) {
        String url = baseUrl + "/members";
        Request req = new Request.Builder().url(url).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { postErr(cb, "Fetch failed: " + e.getMessage()); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                if (!res.isSuccessful()) { postErr(cb, "HTTP " + res.code()); return; }
                String body = res.body() != null ? res.body().string() : "[]";
                Type listType = new TypeToken<List<Member>>(){}.getType();
                List<Member> all = gson.fromJson(body, listType);
                Member match = null;
                if (all != null) for (Member m : all) if (m != null && m.username != null && m.username.equalsIgnoreCase(username)) { match = m; break; }
                if (match != null) postOk(cb, match); else postErr(cb, "Member not found");
            }
        });
    }

    public void updateMemberProfile(Member m, CB<String> cb) {
        final String primaryUrl = baseUrl + "/members/update";
        final String fallbackUrl = baseUrl + "/members";
        String json = gson.toJson(m);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request primary = new Request.Builder().url(primaryUrl).post(body).build();
        client.newCall(primary).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { postErr(cb, "Update failed: " + e.getMessage()); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String msg = res.body() != null ? res.body().string() : "";
                if (res.isSuccessful()) { postOk(cb, msg.isEmpty() ? "Updated" : msg); return; }
                if (res.code() == 404 || res.code() == 405) {
                    Request fb = new Request.Builder().url(fallbackUrl).put(RequestBody.create(json, MediaType.parse("application/json"))).build();
                    client.newCall(fb).enqueue(new Callback() {
                        @Override public void onFailure(Call call, IOException e) { postErr(cb, "Update (fallback) failed: " + e.getMessage()); }
                        @Override public void onResponse(Call call, Response fbRes) throws IOException {
                            String fbMsg = fbRes.body() != null ? fbRes.body().string() : "";
                            if (fbRes.isSuccessful()) postOk(cb, fbMsg.isEmpty() ? "Updated" : fbMsg);
                            else postErr(cb, "Update failed: HTTP " + fbRes.code() + " " + fbMsg);
                        }
                    });
                } else postErr(cb, "Update failed: HTTP " + res.code() + " " + msg);
            }
        });
    }

    public void getMembers(CB<List<Member>> cb) {
        String url = baseUrl + "/members";
        Request req = new Request.Builder().url(url).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { main.post(() -> cb.err(e.getMessage())); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String body = res.body() != null ? res.body().string() : "[]";
                if (!res.isSuccessful()) { main.post(() -> cb.err("HTTP " + res.code() + ": " + body)); return; }
                java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<Member>>(){}.getType();
                List<Member> all = gson.fromJson(body, listType);
                main.post(() -> cb.ok(all));
            }
        });
    }

    public void addMember(Member m, CB<String> cb) {
        String json = gson.toJson(m);
        String primary = baseUrl + "/members/add";
        Request req = new Request.Builder().url(primary).post(RequestBody.create(json, MediaType.parse("application/json"))).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { main.post(() -> cb.err(e.getMessage())); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String msg = res.body() != null ? res.body().string() : "";
                if (res.isSuccessful()) main.post(() -> cb.ok(msg.isEmpty() ? "OK" : msg));
                else if (res.code() == 404 || res.code() == 405) {
                    String fb = baseUrl + "/members";
                    Request fbReq = new Request.Builder().url(fb).post(RequestBody.create(json, MediaType.parse("application/json"))).build();
                    client.newCall(fbReq).enqueue(new Callback() {
                        @Override public void onFailure(Call call, IOException e) { main.post(() -> cb.err(e.getMessage())); }
                        @Override public void onResponse(Call call, Response fbRes) throws IOException {
                            String fbMsg = fbRes.body() != null ? fbRes.body().string() : "";
                            if (fbRes.isSuccessful()) main.post(() -> cb.ok(fbMsg.isEmpty() ? "OK" : fbMsg));
                            else main.post(() -> cb.err("HTTP " + fbRes.code() + ": " + fbMsg));
                        }
                    });
                } else main.post(() -> cb.err("HTTP " + res.code() + ": " + msg));
            }
        });
    }

    public void deleteMember(String username, CB<String> cb) {
        String primary = baseUrl + "/members/" + username;
        Request req = new Request.Builder().url(primary).delete().build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { main.post(() -> cb.err(e.getMessage())); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String msg = res.body() != null ? res.body().string() : "";
                if (res.isSuccessful()) main.post(() -> cb.ok(msg.isEmpty() ? "OK" : msg));
                else if (res.code() == 404 || res.code() == 405) {
                    String fb = baseUrl + "/members/delete";
                    String json = String.format(java.util.Locale.US, "{\"username\":\"%s\"}", username);
                    Request fbReq = new Request.Builder().url(fb).post(RequestBody.create(json, MediaType.parse("application/json"))).build();
                    client.newCall(fbReq).enqueue(new Callback() {
                        @Override public void onFailure(Call call, IOException e) { main.post(() -> cb.err(e.getMessage())); }
                        @Override public void onResponse(Call call, Response fbRes) throws IOException {
                            String fbMsg = fbRes.body() != null ? fbRes.body().string() : "";
                            if (fbRes.isSuccessful()) main.post(() -> cb.ok(fbMsg.isEmpty() ? "OK" : fbMsg));
                            else main.post(() -> cb.err("HTTP " + fbRes.code() + ": " + fbMsg));
                        }
                    });
                } else main.post(() -> cb.err("HTTP " + res.code() + ": " + msg));
            }
        });
    }

    // Notifications (member)
    public void getNotifications(String username, CB<List<NotificationItem>> cb) {
        String url = baseUrl + "/notifications/" + username;
        Request req = new Request.Builder().url(url).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { main.post(() -> cb.err(e.getMessage())); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                if (!res.isSuccessful()) {
                    String body = res.body() != null ? res.body().string() : "";
                    main.post(() -> cb.err("HTTP " + res.code() + (body.isEmpty() ? "" : (": " + body))));
                    return;
                }
                String body = res.body() != null ? res.body().string() : "[]";
                Type listType = new com.google.gson.reflect.TypeToken<List<NotificationItem>>(){}.getType();
                List<NotificationItem> items = gson.fromJson(body, listType);
                main.post(() -> cb.ok(items));
            }
        });
    }

    // Requests (STAFF)
    public void getPendingRequests(CB<List<RequestItem>> cb) {
        String[] urls = new String[] {
                baseUrl + "/requests/pending",
                baseUrl + "/requests",
                baseUrl + "/books/requests"
        };
        fetchFirstList(urls, RequestItem.class, cb);
    }

    public void approveRequest(RequestItem r, CB<String> cb) {
        String json = r.id != null
                ? String.format(java.util.Locale.US, "{\"id\":%d}", r.id)
                : String.format(java.util.Locale.US, "{\"username\":\"%s\",\"book_title\":\"%s\"}", safe(r.username), safe(r.book_title));
        postToFirst(new String[] { baseUrl + "/requests/approve", baseUrl + "/books/approve" }, json, cb);
    }

    public void denyRequest(RequestItem r, CB<String> cb) {
        String json = r.id != null
                ? String.format(java.util.Locale.US, "{\"id\":%d}", r.id)
                : String.format(java.util.Locale.US, "{\"username\":\"%s\",\"book_title\":\"%s\"}", safe(r.username), safe(r.book_title));
        postToFirst(new String[] { baseUrl + "/requests/deny", baseUrl + "/books/deny" }, json, cb);
    }

    // internal helpers (list with fallbacks)
    private <T> void fetchFirstList(String[] urls, Class<T> clazz, CB<List<T>> cb) {
        fetchFirstListRec(urls, 0, clazz, cb);
    }
    private <T> void fetchFirstListRec(String[] urls, int idx, Class<T> clazz, CB<List<T>> cb) {
        if (idx >= urls.length) { postErr(cb, "No working endpoint for list"); return; }
        Request req = new Request.Builder().url(urls[idx]).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { fetchFirstListRec(urls, idx + 1, clazz, cb); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                if (!res.isSuccessful()) { fetchFirstListRec(urls, idx + 1, clazz, cb); return; }
                String body = res.body() != null ? res.body().string() : "[]";
                Type listType = TypeToken.getParameterized(List.class, clazz).getType();
                List<T> list = gson.fromJson(body, listType);
                postOk(cb, list);
            }
        });
    }

    // internal helpers (post to first working endpoint)
    private void postToFirst(String[] urls, String json, CB<String> cb) {
        postToFirstRec(urls, 0, json, cb);
    }
    private void postToFirstRec(String[] urls, int idx, String json, CB<String> cb) {
        if (idx >= urls.length) { postErr(cb, "No working endpoint for operation"); return; }
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request req = new Request.Builder().url(urls[idx]).post(body).build();
        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { postToFirstRec(urls, idx + 1, json, cb); }
            @Override public void onResponse(Call call, Response res) throws IOException {
                String msg = res.body() != null ? res.body().string() : "";
                if (res.isSuccessful()) postOk(cb, msg.isEmpty() ? "OK" : msg);
                else postToFirstRec(urls, idx + 1, json, cb);
            }
        });
    }

    private static String safe(String s) { return s == null ? "" : s; }
    private <T> void postOk(CB<T> cb, T data) { main.post(() -> cb.ok(data)); }
    private void postErr(CB<?> cb, String message) { main.post(() -> cb.err(message)); }
}
