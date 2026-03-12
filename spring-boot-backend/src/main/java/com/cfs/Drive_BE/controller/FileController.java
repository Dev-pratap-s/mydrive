package com.cfs.Drive_BE.controller;

import com.cfs.Drive_BE.entity.FileEntity;
import com.cfs.Drive_BE.services.FileServiceStorage;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;


@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {

    private  final FileServiceStorage fileServiceStorage;

    public FileController(FileServiceStorage fileServiceStorage){
        this.fileServiceStorage = fileServiceStorage;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file")MultipartFile file,@RequestParam(value = "parentFolderId",required = false)Long parentFolderId)
    {
        try {
            String response =fileServiceStorage.saveFile(file,parentFolderId);
            return ResponseEntity.ok(response);
        }catch (Exception e) {
            return ResponseEntity.status(500).body("file upload failed");
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id){
        try{
            FileEntity fileEntity = fileServiceStorage.getFileById(id);
            Path path = Paths.get(fileEntity.getPath());
            Resource resource= new UrlResource(path.toUri());
            return ResponseEntity.ok().header("content-Disposition","attachment;filename=\""+fileEntity.getName()+"\"")
                    .body(resource);
        }catch (Exception e){
            return ResponseEntity.status(404).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileEntity>> listfiles(@RequestParam(value = "parentFolderId",required = false) Long parentFolderId ){
        List<FileEntity> files;
        if (parentFolderId==null){
            files =fileServiceStorage.getFilesFolder(null);
        }
        else {
            files= fileServiceStorage.getFilesFolder(parentFolderId);
        }
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id){
        try{
            FileEntity fileEntity = fileServiceStorage.getFileById(id);
            Path path = Paths.get(fileEntity.getPath());
            Files.deleteIfExists(path);
            fileServiceStorage.deleteById(id);
            return ResponseEntity.ok("file deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("failed to delete file");
        }
    }


}
