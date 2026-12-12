package com.phonebridge.companion;
import com.google.gson.JsonObject;import okhttp3.*;import okio.ByteString;import java.util.concurrent.TimeUnit;
public class PhoneBridgeSocket {
 private final OkHttpClient client=new OkHttpClient.Builder().readTimeout(0,TimeUnit.MILLISECONDS).build();private final String address;private WebSocket socket;
 PhoneBridgeSocket(String a){address=a;}
 void connect(){String u=address.contains("://")?address:"ws://"+address;if(!u.endsWith("/ws/phone"))u+="/ws/phone";Request r=new Request.Builder().url(u).build();socket=client.newWebSocket(r,new WebSocketListener(){@Override public void onMessage(WebSocket ws,String text){try{JsonObject c=com.google.gson.JsonParser.parseString(text).getAsJsonObject();RemoteAccessibilityService.handle(c);}catch(Exception ignored){}}});}
 void sendFrame(byte[] b){if(socket!=null)socket.send(ByteString.of(b));}
 void close(){if(socket!=null)socket.close(1000,"Session ended");client.dispatcher().executorService().shutdown();}
}