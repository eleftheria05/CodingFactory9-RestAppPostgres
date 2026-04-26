package gr.aueb.cf.eduapp.core.exceptions;

public class FileUploadException extends AppServerException {

    public FileUploadException(String message) {
        super("FileUploadError", message);
    }
}
