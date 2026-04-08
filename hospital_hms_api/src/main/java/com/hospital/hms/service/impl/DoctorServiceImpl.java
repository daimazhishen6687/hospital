package com.hospital.hms.service.impl;

import com.hospital.common.exception.GlobalException;
import com.hospital.hms.dao.DoctorDao;
import com.hospital.hms.service.DoctorService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;

@Service
@Slf4j
public class DoctorServiceImpl implements DoctorService {
    @Autowired
    private DoctorDao doctorDao;

    @Value("${minio.endpoint}")
    private String endpoint;
    @Value("${minio.access-key}")
    private String accessKey;
    @Value("${minio.secret-key}")
    private String secretKey;
    @Value("${minio.bucket-name}")
    private String bucketName;
    // 在类中定义常量
    private static final String DOCTOR_FILE_PREFIX = "doctor-";  // 文件名前缀
    private static final String FILE_EXTENSION = ".jpg";  // 文件扩展名
    private static final int MAX_FILE_SIZE = 5 * 1024 * 1024;  // 最大文件上传大小，5MB

    @Override
    @Transactional
    public void updatePicture(MultipartFile file, Integer doctorId) {
        try {
            String filename = DOCTOR_FILE_PREFIX + doctorId + FILE_EXTENSION;

            // 使用构建器模式初始化 MinioClient，连接到Minio服务器
            MinioClient minioClient = MinioClient.builder()
                    .endpoint(endpoint)  // Minio服务器地址
                    .credentials(accessKey, secretKey)  // Minio认证的accessKey和secretKey
                    .build();

            // 上传文件到Minio
            /*
             * -1：表示流的大小不确定或不需要提前指定。MinioClient 会通过流的结束来自动判断文件的大小。它在处理不确定大小的文件时非常有用，尤其是当你没有提前知道文件的大小时。
             * */
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)  // 指定存储桶的名称
                            .object("doctor/" + filename)  // 设置存储路径和文件名
                            .stream(file.getInputStream(), -1, MAX_FILE_SIZE)  // 设置上传流、文件长度和最大文件大小，-1
                            .contentType("image/jpeg")  // 设置文件类型为JPEG图片
                            .build()
            );

            // 封装更新图片地址的参数，并更新数据库
            HashMap<String, Object> updateParams = new HashMap<>();
            updateParams.put("id", doctorId);  // 设置医生ID
            updateParams.put("photo", "/doctor/" + filename);  // 设置图片路径
            // 更新数据库中的图片路径信息
            doctorDao.updatePicture(updateParams);
        }catch (Exception e) {
            log.error("照片更新失败",e);
            throw new GlobalException("照片更新失败");
        }
    }
}
