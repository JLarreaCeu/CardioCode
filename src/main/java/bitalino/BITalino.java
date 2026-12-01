package bitalino;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Vector;
import javax.bluetooth.RemoteDevice;
import javax.microedition.io.Connector;
import javax.microedition.io.StreamConnection;


public class BITalino {

    private int[] analogChannels = null; //auxiliary variable, array with list of analog inputs to be acquired from the device.
    private int number_bytes = 0;  //auxiliary vairable, number of bytes expected for a frame sent by the device.
    private StreamConnection hSocket = null; //Bluetooth socket connection with the BITalino device.
    private DataInputStream iStream = null; //Stream with data that comes from BITalino device.
    DataOutputStream oStream = null; //Stream used to send commands to BITalino device.

    /**
     * Creates a BITalino objec that isn't connected yet.
     */
    public BITalino() {
    }

    /**
     * Searches close Bluetooth devices.
     * Waits checking every second, until the Bluetooh requests are done.
     * @return BITalino devices found.
     * @throws InterruptedException, used if the thread is interrupted in the wait.
     */
    public Vector<RemoteDevice> findDevices() throws InterruptedException {

        DeviceDiscoverer finder = new DeviceDiscoverer();
        while (finder.inqStatus == null) {
            Thread.sleep(1000);
        }
        finder.inqStatus = null;
        return finder.remoteDevices;
    }

    /**
     * Connects to the device with default sampling rate of 1000Hz.
     * @param macAdd, MAC address of the device.
     * @throws Throwable, if the connection can't be opened, or if there is an error with the sampling rate.
     */
    public void open(String macAdd) throws Throwable {
        open(macAdd, 1000);

    }

    /**
     * Connects device through Bluetooth and sets sampling rate.
     * @param macAdd, MAC adress of the device
     * @param samplingRate, samples per second {1000,100,10,1}
     * @throws BITalinoException:
     * - .MACADDRESS_NOT_VALID: if MAC adress does not have 12 characters.
     * - .SAMPLING_RATE_NOT_DEFINED: if sampling rate can't be sent.
     */
    public void open(String macAdd, int samplingRate) throws BITalinoException {
        if (macAdd.split(":").length > 1) {
            macAdd = macAdd.replace(":", "");

        }
        if (macAdd.length() != 12) {
            throw new BITalinoException(BITalinoErrorTypes.MACADDRESS_NOT_VALID);
        }
        try {
            hSocket = (StreamConnection) Connector.open("btspp://" + macAdd + ":1", Connector.READ_WRITE);
            iStream = hSocket.openDataInputStream();
            oStream = hSocket.openDataOutputStream();
            Thread.sleep(2000);
        } catch (Exception e) {
            close();
        }
        try {
            int variableToSend = 0;
            switch (samplingRate) {
                case 1000:
                    variableToSend = 0x3;
                    break;
                case 100:
                    variableToSend = 0x2;
                    break;
                case 10:
                    variableToSend = 0x1;
                    break;
                case 1:
                    variableToSend = 0x0;
                    break;
                default:
                    close();
            }
            variableToSend = (variableToSend << 6) | 0x03;
            Write(variableToSend);
        } catch (Exception e) {
            throw new BITalinoException(BITalinoErrorTypes.SAMPLING_RATE_NOT_DEFINED);
        }
    }

    /**
     * Strats acquisition of given analog channels.
     * @param anChannels, analog channels from 0(a1) to 5(A6) channels.
     * @throws BITalinoException:
     * - .ANALOG_CHANNELS_NOT_VALID: If the list is empty, has more than 6 channels or contains a channel that isn't in the range 0-5.
     * - .BT_DEVICE_NOT_CONNECTED: when the start command isn't sent.
     * @throws Throwable
     */
    public void start(int[] anChannels) throws Throwable {
        analogChannels = anChannels;
        if (analogChannels.length > 6 | analogChannels.length == 0) {
            throw new BITalinoException(BITalinoErrorTypes.ANALOG_CHANNELS_NOT_VALID);
        } else {
            int bit = 1;
            for (int i : anChannels) {
                if (i < 0 | i > 5) {
                    throw new BITalinoException(BITalinoErrorTypes.ANALOG_CHANNELS_NOT_VALID);
                } else {
                    bit = bit | 1 << (2 + i);
                }
            }
            int nChannels = analogChannels.length;
            if (nChannels <= 4) {
                number_bytes = (int) Math.ceil(((float) 12 + (float) 10 * nChannels) / 8);

            } else {
                number_bytes = (int) Math.ceil(((float) 52 + (float) 6 * (nChannels - 4)) / 8);
            }
            try {
                Write(bit);
            } catch (Exception e) {
                throw new BITalinoException(BITalinoErrorTypes.BT_DEVICE_NOT_CONNECTED);
            }
        }
    }

    /**
     * Stops acquisition. Device goes back to resting mode, but the connection stays open.
     * @throws BITalinoException:
     * - .BT_DEVICE_NOT_CONNECTED: when the start command isn't sent.
     */
    public void stop() throws BITalinoException {
        try {
            Write(0);
        } catch (Exception e) {
            throw new BITalinoException(BITalinoErrorTypes.BT_DEVICE_NOT_CONNECTED);
        }
    }

    /**
     * Closes Bluetooth connection and its streams.
     * @throws BITalinoException:
     * - .BT_DEVICE_NOT_CONNECTED: when there is no connection opened or when it can't be close.
     */
    public void close() throws BITalinoException {
        try {
            hSocket.close();
            iStream.close();
            oStream.close();
            hSocket = null;
            iStream = null;
            oStream = null;
        } catch (Exception e) {
            throw new BITalinoException(BITalinoErrorTypes.BT_DEVICE_NOT_CONNECTED);
        }
    }

    /**
     * Send a one byte command to the device and waits until the device process it, for one second.
     * @param data, command
     * @throws BITalinoException:
     * - .LOST_COMMUNICATION: when the command isn't sent.
     */
    public void Write(int data) throws BITalinoException {
        try {
            oStream.write(data);
            oStream.flush();
            Thread.sleep(1000);
        } catch (Exception e) {
            throw new BITalinoException(BITalinoErrorTypes.LOST_COMMUNICATION);
        }
    }

    /**
     * Sets the battery threshold: the LED of the device turns on when the value
     * battery level is below the value.
     * @param value, threshold between 0 and 63.
     * @throws BITalinoException:
     * - .THRESHOLD_NOT_VALID: If the value isn't in the range of 0-63.
     */
    public void battery(int value) throws BITalinoException {
        int Mode;
        if (value >= 0 && value <= 63) {
            Mode = value << 2;
            Write(Mode);
        } else {
            throw new BITalinoException(BITalinoErrorTypes.THRESHOLD_NOT_VALID);
        }
    }

    /**
     * Sets the digital outputs of the device.
     * @param digitalArray, four values, there is one per digital output. 0 (low), 1(high)
     * @throws BITalinoException:
     * - DIGITAL_CHANNELS_NOT_VALID: if the array doesn't have four items, or the values aren't 0-1.
     */
    public void trigger(int[] digitalArray) throws BITalinoException {
        if (digitalArray.length != 4) {
            throw new BITalinoException(BITalinoErrorTypes.DIGITAL_CHANNELS_NOT_VALID);
        } else {
            int data = 3;
            for (int i = 0; i < digitalArray.length; i++) {
                if (digitalArray[i] < 0 | digitalArray[i] > 1) {
                    throw new BITalinoException(BITalinoErrorTypes.DIGITAL_CHANNELS_NOT_VALID);
                } else {
                    data = data | digitalArray[i] << (2 + i);
                }
            }
            Write(data);
        }
    }

    /**
     * Asks device for its firmware version
     * It reads the answer byte by byte until end of line.
     * @return version text sent by the device.
     * @throws BITalinoException
     * @throws IOException
     */
    public String version() throws BITalinoException, IOException {
        try {
            Write(7);
            byte[] version = new byte[30];
            String test = "";
            int i = 0;
            while (true) {
                iStream.read(version, i, 1);
                i++;
                test = new String(new byte[]{version[i - 1]});
                if (test.equals("\n")) {
                    break;
                }
            }
            return new String(version);

        } catch (Exception e) {
            throw new BITalinoException(BITalinoErrorTypes.LOST_COMMUNICATION);
        }
    }

    /**
     * Decodes one frame received form the device.
     * @param buffer, the bytes form one frame
     * @return an array with one decoded frame.
     * @throws IOException, used for compatibility with the original SDK.
     * @throws BITalinoException:
     * - .INCORRECT_DECODE: when the frame can't be decoded.
     */
    private Frame[] decode(byte[] buffer) throws IOException, BITalinoException {
        try {
            Frame[] frames = new Frame[1];
            int j = (number_bytes - 1), i = 0, CRC = 0, x0 = 0, x1 = 0, x2 = 0, x3 = 0, out = 0, inp = 0;
            CRC = (buffer[j - 0] & 0x0F) & 0xFF;

            for (int bytes = 0; bytes < number_bytes; bytes++) {
                for (int bit = 7; bit > -1; bit--) {
                    inp = (buffer[bytes]) >> bit & 0x01;
                    if (bytes == (number_bytes - 1) && bit < 4) {
                        inp = 0;
                    }
                    out = x3;
                    x3 = x2;
                    x2 = x1;
                    x1 = out ^ x0;
                    x0 = inp ^ out;
                }
            }
            if (CRC == ((x3 << 3) | (x2 << 2) | (x1 << 1) | x0)) {

                frames[i] = new Frame();
                frames[i].seq = (short) ((buffer[j - 0] & 0xF0) >> 4) & 0xf;
                frames[i].digital[0] = (short) ((buffer[j - 1] >> 7) & 0x01);
                frames[i].digital[1] = (short) ((buffer[j - 1] >> 6) & 0x01);
                frames[i].digital[2] = (short) ((buffer[j - 1] >> 5) & 0x01);
                frames[i].digital[3] = (short) ((buffer[j - 1] >> 4) & 0x01);

            switch (analogChannels.length - 1) {
                case 5:
                    frames[i].analog[5] = (short) ((buffer[j - 7]) & 0x3F);
                case 4:
                    frames[i].analog[4] = (short) ((((buffer[j - 6] & 0x0F) << 2) | ((buffer[j - 7] & 0xc0) >> 6)) & 0x3f);
                case 3:
                    frames[i].analog[3] = (short) ((((buffer[j - 5] & 0x3F) << 4) | ((buffer[j - 6] & 0xf0) >> 4)) & 0x3ff);

                case 2:
                    frames[i].analog[2] = (short) ((((buffer[j - 4] & 0xff) << 2) | (((buffer[j - 5] & 0xc0) >> 6))) & 0x3ff);
                case 1:
                    frames[i].analog[1] = (short) ((((buffer[j - 2] & 0x3) << 8) | (buffer[j - 3]) & 0xff) & 0x3ff);
                case 0:
                    frames[i].analog[0] = (short) ((((buffer[j - 1] & 0xF) << 6) | ((buffer[j - 2] & 0XFC) >> 2)) & 0x3ff);
            }
        }
        else{
            frames[i] = new Frame();
            frames[i].seq = -1;
        }
        return frames;
    }catch(Exception e)

    {
        throw new BITalinoException(BITalinoErrorTypes.INCORRECT_DECODE);
    }
    }

    /**
     * Reads a number of samples (frames) of the device. It waits until all have arrived.
     * @param nSamples, number of samples that are read.
     * @return the frames read.
     * @throws BITalinoException:
     * - .LOST_COMMUNICATION: if the data can't be read
     */
    public Frame[] read(int nSamples)throws BITalinoException{
        try{
            Frame[]frames=new Frame[nSamples];
            byte[]buffer=new byte[number_bytes];
            byte[]bTemp=new byte[1];
            int i=0;
            while(i<nSamples){
                iStream.readFully(buffer,0,number_bytes);
                Frame[] f=decode(buffer);
                if (f[0].seq==-1){
                    while (f[0].seq==-1) {
                        iStream.readFully(bTemp,0,1);
                        for(int j=0;j<number_bytes-1;j++){
                            buffer[j]=buffer[j+1];
                        }
                        buffer[number_bytes-1]=bTemp[0];
                        f=decode(buffer);
                    }
                    frames[i]=f[0];
                }
                else{
                    frames[i]=f[0];
                }
                i++;

            }return frames;

        } catch (Exception e) {
            throw new BITalinoException(BITalinoErrorTypes.LOST_COMMUNICATION);
        }
}


}
