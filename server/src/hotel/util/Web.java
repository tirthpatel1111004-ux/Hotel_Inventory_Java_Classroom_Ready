package hotel.util;
import com.sun.net.httpserver.HttpExchange;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class Web {
    public static Map<String,String> form(String raw) {
        Map<String,String> result=new HashMap<>();
        if(raw==null)return result;
        for(String part:raw.split("&")) {
            if(part.isEmpty())continue;
            String[] kv=part.split("=",2);
            result.put(decode(kv[0]),kv.length==2?decode(kv[1]):"");
        }
        return result;
    }
    private static String decode(String v) {
        return URLDecoder.decode(v,StandardCharsets.UTF_8);
    }
    public static Map<String,String> params(HttpExchange x)throws Exception {
        String method=x.getRequestMethod();
        if(method.equals("GET"))return form(x.getRequestURI().getRawQuery());
        if(!method.equals("POST"))throw new IllegalArgumentException("Unsupported method");
        if(x.getRequestBody().available()>32768)throw new IllegalArgumentException("Form too large");
        byte[] bytes=x.getRequestBody().readNBytes(32769);
        if(bytes.length>32768)throw new IllegalArgumentException("Form too large");
        return form(new String(bytes,StandardCharsets.UTF_8));
    }
    public static int number(Map<String,String> p,String k) {
        return Integer.parseInt(p.getOrDefault(k,""));
    }
    public static String str(Map<String,String> p,String k) {
        return p.getOrDefault(k,"").trim();
    }
    public static void send(HttpExchange x,int status,String type,byte[] bytes)throws Exception {
        x.getResponseHeaders().set("Content-Type",type);
        x.getResponseHeaders().set("X-Content-Type-Options","nosniff");
        x.getResponseHeaders().set("Cache-Control","no-store");
        x.sendResponseHeaders(status,bytes.length);
        try(var out=x.getResponseBody()) {
            out.write(bytes);
        }
    }
    public static void json(HttpExchange x,int status,Object data)throws Exception {
        send(x,status,"application/json; charset=utf-8",Json.of(data).getBytes(StandardCharsets.UTF_8));
    }
    public static void redirect(HttpExchange x, String path) throws Exception {
        x.getResponseHeaders().set("Location", path);
        x.sendResponseHeaders(302, -1);
        x.close();
    }

    public static void error(HttpExchange x,int status,String message)throws Exception {
        json(x,status,Map.of("error",message));
    }
}
