package com.alvafusion.attendance.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.alvafusion.attendance.dto.FaceRecDTO;
import com.alvafusion.attendance.model.FacialRecognition;
import com.alvafusion.attendance.repository.FaceRecognitionRepository;
import com.alvafusion.attendance.repository.OrganisationMemberRepository;

@Service
public class FacialReconitionService {
    @Value("${file.upload-dir}")
    String uploadFolder;
    @Autowired
    FaceRecognitionRepository faceRecognitionRepository;
    @Autowired
    OrganisationMemberRepository organisationMemberRepository;




    public void saveFace(FaceRecDTO faceRecDTO){
    
    String imageFile64 = faceRecDTO.getImage();
    String imageFileName = faceRecDTO.getFrpicName();
    if(faceRecDTO.getUserId() !=null){
        Optional<FacialRecognition> saved=faceRecognitionRepository.findAttendanceByDate(LocalDate.now().toString(), Long.parseLong(faceRecDTO.getUserId())); 
       if(saved.isEmpty()){
        saveBase64Image(imageFile64, uploadFolder, imageFileName);
        FacialRecognition facialRecognition  = faceRecDTO.generateFacialRecognition();
      facialRecognition.setOrganisationMember(organisationMemberRepository.findById(Long.parseLong(faceRecDTO.getUserId())).get());
      getLocalTimeFrom(faceRecDTO, facialRecognition); 
      faceRecognitionRepository.save(facialRecognition);

    }else{
        FacialRecognition rec = saved.get();
        if(faceRecDTO.getSnapTime() < saved.get().getSnapTime()){
            saveBase64Image(imageFile64, uploadFolder, imageFileName);
            rec.setSnapTime(faceRecDTO.getSnapTime());
            rec.setDeviceId(faceRecDTO.getDeviceId());
            rec.setDeviceIp(faceRecDTO.getDeviceIp());
            rec.setExitTime(rec.getSnapTime());
            rec.setFrpicName(imageFileName);
            getLocalTimeFrom(faceRecDTO, rec); 

            faceRecognitionRepository.save(rec);
        }else{
             rec.setExitTime(faceRecDTO.getSnapTime());
             faceRecognitionRepository.save(rec);
        }
    }
        
    }


}


public static void saveBase64Image(String base64Image, String directory, String filename)  {
    
        byte[] imageBytes = Base64.getDecoder().decode(base64Image);
        Path dirPath = Paths.get(directory);
        Path filePath = dirPath.resolve(filename);

        // Write image bytes to file
        try {
            Files.write(filePath, imageBytes);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        System.out.println("✅ Image saved to: " + filePath.toAbsolutePath());
    }


    public void getLocalTimeFrom(FaceRecDTO dto,FacialRecognition facialRecognition){
      LocalTime timeToReport = facialRecognition.getOrganisationMember().getCategory().getStartTime();
      LocalTime localTime = Instant.ofEpochMilli(dto.getSnapTimeMs())
                                     .atZone(ZoneId.systemDefault())
                                     .toLocalTime();
      facialRecognition.setTimeIn(localTime.toString());
      facialRecognition.setMinutesLate((localTime.toSecondOfDay()-timeToReport.toSecondOfDay())/60);
      facialRecognition.setTimeStatus(localTime.toSecondOfDay()-timeToReport.toSecondOfDay()>60?"Late":"Early");
    

    }

}
