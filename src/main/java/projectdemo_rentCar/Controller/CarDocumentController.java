package projectdemo_rentCar.Controller;
import projectdemo_rentCar.Entity.CarDocument;
import projectdemo_rentCar.Service.CarDocumentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/documents")
public class CarDocumentController {
    private final CarDocumentService documentService;

    public CarDocumentController(CarDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload/{carId}")
    public ResponseEntity<String> uploadDocument(@PathVariable Long carId,
                                                 @RequestParam("file") MultipartFile file,
                                                 @RequestParam("documentType") String documentType) throws IOException {
        return ResponseEntity.ok(documentService.uploadCarDocument(carId, file, documentType));
    }

    @GetMapping("/{docId}")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable Long docId) {
        byte[] data = documentService.downloadCarDocument(docId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(data);
    }

    @GetMapping("/car/{carId}")
    public ResponseEntity<List<CarDocument>> getDocuments(@PathVariable Long carId) {
        return ResponseEntity.ok(documentService.getCarDocuments(carId));
    }
}
