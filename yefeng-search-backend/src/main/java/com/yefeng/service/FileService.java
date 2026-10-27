package com.yefeng.service;

import com.yefeng.model.entity.BankInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {
    List<BankInfo> uploadExcel(MultipartFile file);
}
