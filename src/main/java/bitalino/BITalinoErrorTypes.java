package bitalino;

/**
 * Types of errors that the BITalino driver detects.
 */
public enum BITalinoErrorTypes {
    BT_DEVICE_NOT_CONNECTED(0,"Bluetooth Device not connected"), //The Bluetooth device is not connected or that connection can't be opened.
    PORT_COULD_NOT_BE_OPENED(1,"the communication port couldn't be initialized. The provided parameters could not be set."), //The communication port with the parameters it has couldn't be initialised.
    DEVICE_NOT_IDLE(2,"Device is not in idle mode"), //Device isn't in idle mode.
    DEVICE_NOT_IN_ACQUISITION_MODE(3,"Device is not in acquisition mode"), //Device isn't in acquistion mode.
    SAMPLING_RATE_NOT_DEFINED(4,"The sampling rate chosen can't be set in BITaline. Choose 1000,100,10 or 1"), //The sampling rate isn't in the valid values (1000,1000,10,1 Hz).
    LOST_COMMUNICATION(5,"The computer lost communication"), //The communication with device is lost while working with it.
    INVALID_PARAMETER(6,"INVALID_PARAMETER"), //A parameter isn't valid.
    THRESHOLD_NOT_VALID(7,"The threshold value must be between 0 and 63"), //The battery threshold isn't between the valid values 0-63.
    ANALOG_CHANNELS_NOT_VALID(8,"The number of analog channels available are between 0 and 5"), //When the list of analog channels is empty, without valid values or too long.
    INCORRECT_DECODE(9,"Incorrect date to be decoded"), //The frame form device isn't coded.
    DIGITAL_CHANNELS_NOT_VALID(10,"To set the digital outputs, the inputs array must have 4 items, one for each channel."), //The digital outputs array doesn't have the values permitted or valid ones.
    MACADDRESS_NOT_VALID(11, "MAC address not valid"), //The MAC address doesn't have 12 hexadecimal characters.
    UNDEFINED(12, "UNDEFINED ERROR"); //Unknown error.

    private final int value; //Numeric value of the error.
    private final String name; //Message of the error.

    /**
     * Creates an error type
     * @param value, numeric value of the error.
     * @param name, message of the error.
     */
    BITalinoErrorTypes(int value,String name){
        this.value=value;
        this.name=name;
    }

    /**
     * Returns numeric code of error
     * @return the error code (0-12)
     */
    public int getValue(){

        return value;
    }

    /**
     * Returns message of error
     * @return the error message.
     */
    public String getName(){
        return name;
    }

    /**
     * Finds error type that has the code.
     * @param val numeric code of error.
     * @return the matching error type.
     */
    public static final BITalinoErrorTypes getType(int val){
        for(BITalinoErrorTypes t:BITalinoErrorTypes.values()){
            if(t.getValue()==val)
                return t;
        }
        return UNDEFINED;
    }

    /**
     * Finds error type that has give message
     * @param val message of error.
     * @return matching error type
     */
    public static final BITalinoErrorTypes getType(String val){
        for(BITalinoErrorTypes t: BITalinoErrorTypes.values()){
            if(t.getName().equals(val))
                return t;
        }
        return UNDEFINED;
    }
}
