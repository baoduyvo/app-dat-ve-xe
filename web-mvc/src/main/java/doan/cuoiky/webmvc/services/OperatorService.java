package doan.cuoiky.webmvc.services;

import doan.cuoiky.webmvc.apis.OperatordApi;
import doan.cuoiky.webmvc.config.APIClient;
import doan.cuoiky.webmvc.config.ApiExecutor;

import doan.cuoiky.webmvc.dtos.reponse.BaseResponse;
import doan.cuoiky.webmvc.dtos.reponse.PaginationResult;
import doan.cuoiky.webmvc.dtos.reponse.admin.route.RouteResponseDTO;
import doan.cuoiky.webmvc.dtos.request.admin.operators.OperatorResponseDTO;
import doan.cuoiky.webmvc.dtos.request.operator.OperatorCreateRequestDTO;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service("operator")
public class OperatorService {
    private final OperatordApi operatordApi;

    public OperatorService() {
        this.operatordApi = APIClient
                .getClient()
                .create(OperatordApi.class);
    }

    public BaseResponse<OperatorResponseDTO> register(
            OperatorCreateRequestDTO body,
            MultipartFile file
    ) {
        try {
            String token = ApiExecutor.bearer();

            // convert file
            MultipartBody.Part filePart = null;
            if (file != null && !file.isEmpty()) {
                RequestBody fileBody = RequestBody.create(
                        file.getBytes(),
                        MediaType.parse(file.getContentType())
                );

                filePart = MultipartBody.Part.createFormData(
                        "file",
                        file.getOriginalFilename(),
                        fileBody
                );
            }

            return ApiExecutor.execute(
                    operatordApi.register(
                            token,
                            rb(body.getName()),
                            rb(body.getSlug()),
                            rb(body.getBusinessLicense()),
                            rb(body.getTaxCode()),
                            rb(body.getAddress()),
                            rb(body.getCity()),
                            rb(body.getState()),
                            rb(body.getCountry()),
                            rb(body.getPostalCode()),
                            rb(body.getPhone()),
                            rb(body.getEmail()),
                            rb(body.getDescription()),
                            filePart
                    )
            );

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private RequestBody rb(String value) {
        return RequestBody.create(
                value == null ? "" : value,
                MediaType.parse("text/plain")
        );
    }

    public BaseResponse<PaginationResult<OperatorResponseDTO>> getOperators(int page0, int size) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(operatordApi.getOperators(token, page0, size));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public BaseResponse<OperatorResponseDTO> isVerifyOperators(Long id) {
        try {
            String token = ApiExecutor.bearer();
            return ApiExecutor.execute(operatordApi.isActiveOperators(token, id));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
