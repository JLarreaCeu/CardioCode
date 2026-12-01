package bitalino;

/**
 * Exception used by the bITalino drive when an operation with the device fails.
 */
public class BITalinoException extends Exception {


    private static final long serialVersionUID=1L; //Version number used for serialization

    /**
     * Creates an exception for the given error type.
     * @param errorType: type of error, its message becomes the message of the exception.
     */
    public BITalinoException(BITalinoErrorTypes errorType){
        super(errorType.getName());
        code=errorType.getValue();
    }

    public int code; //Numeric value of the error.


}

