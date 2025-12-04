package com.liftore.apis.base;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.exception.RDBaseException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class RDHeaderService {

    //in jwt filter exception does not handled by RDBaseException because it is after filter layer that why returning null
    public String getHeader(String headerName, boolean isReturnNull) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String headerValue = request.getHeader(headerName);
            if (!CommonUtils.isValidString(headerValue)) {
                if (!isReturnNull) {
                    throw new RDBaseException("Header partner not found", HttpStatus.NOT_FOUND.value());
                }
                return null;
            }
            return headerValue.trim();
        }
        if (!isReturnNull) {
            throw new RDBaseException("Header partner not found", HttpStatus.NOT_FOUND.value());
        }
        return null;
    }

    public String getPartner() {
        return getHeader("Partner",false);
    }
    public String getPartner(boolean isReturnNull) {
        return getHeader("Partner",isReturnNull);
    }
}
