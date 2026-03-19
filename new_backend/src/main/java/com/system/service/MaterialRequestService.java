package com.system.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.order.*;
import com.system.entity.OrderLink.MaterialRequest;
import com.system.entity.ResponseResult;

public interface MaterialRequestService extends IService<MaterialRequest> {
    ResponseResult createRequest(MaterialRequestDTO dto, Long currentUserId);
    ResponseResult cancelRequest(Long id);
    ResponseResult matchPurchaseOrder(MatchPurchaseDTO dto);
    ResponseResult confirmArrival(ArriveConfirmDTO dto);
    ResponseResult getRequestList(MaterialRequestQueryDTO dto);
    ResponseResult getRequestDetail(Long id);
}
