package com.yefeng.service.impl;

import cn.hutool.core.util.StrUtil;
import com.yefeng.common.ErrorCode;
import com.yefeng.exception.BusinessException;
import com.yefeng.model.entity.BankInfo;
import com.yefeng.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.context.AnalysisContext;
import org.apache.fesod.sheet.read.listener.ReadListener;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
public class FileServiceImpl implements FileService {
    @Override
    public List<BankInfo> uploadExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请上传文件");
        }

        Pattern excelFilenamePattern = Pattern.compile(".+\\.[xX][lL][sS][xX]?");
        String filename = file.getOriginalFilename();
        if (StrUtil.isBlank(filename) || !excelFilenamePattern.matcher(filename).matches()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "仅支持 Excel 文件（.xls、.xlsx）");
        }
        int batchSize = 1000;
        List<BankInfo> buffer = new ArrayList<>(batchSize);
        try {
            FesodSheet.read(file.getInputStream(), BankInfo.class, new ReadListener<BankInfo>() {
                @Override
                public void invoke(BankInfo row, AnalysisContext context) {
                    buffer.add(row);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    log.info("读取完成Excel文件，总共{}条数据", buffer.size());
                }
            }).headRowNumber(1).sheet("Sheet1").doRead();
        } catch (Exception exception) {
            log.error("银行联行号 Excel 导入失败", exception);
        }
        return buffer;
    }
}
