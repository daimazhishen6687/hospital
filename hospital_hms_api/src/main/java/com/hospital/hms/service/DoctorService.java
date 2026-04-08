package com.hospital.hms.service;

import org.springframework.web.multipart.MultipartFile;

public interface DoctorService {

    void updatePicture(MultipartFile file, Integer doctorId);
}
