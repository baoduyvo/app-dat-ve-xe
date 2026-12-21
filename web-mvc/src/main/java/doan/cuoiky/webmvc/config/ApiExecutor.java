package doan.cuoiky.webmvc.config;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import retrofit2.Call;
import retrofit2.Response;

import java.net.SocketTimeoutException;

public class ApiExecutor {

    public static String bearer() {
        String token = getToken();
        if (token == null || token.isBlank()) return null;
        return token.startsWith("Bearer ") ? token : "Bearer " + token;
    }

    public static String getToken() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attrs == null) return null;

        HttpServletRequest request = attrs.getRequest();
        HttpSession session = request.getSession(false);

        if (session == null) return null;

        Object t = session.getAttribute("accessToken");
        if (t == null) t = session.getAttribute("token");
        if (t == null) t = session.getAttribute("jwt");

        return t != null ? String.valueOf(t) : null;
    }

    public static <T> BaseResponse<T> execute(Call<BaseResponse<T>> call) {
        try {
            Response<BaseResponse<T>> res = call.execute();

            if (res.isSuccessful() && res.body() != null) {
                return res.body(); // 👈 TRẢ NGUYÊN BaseResponse
            }

            String err = (res.errorBody() != null)
                    ? res.errorBody().string()
                    : ("HTTP " + res.code());

            throw new RuntimeException("HTTP " + res.code() + " - " + err);

        } catch (SocketTimeoutException te) {
            throw new RuntimeException(
                    "timeout (server API có thể đang sleep/cold start). Thử lại sau 10-20 giây.",
                    te
            );
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

}
