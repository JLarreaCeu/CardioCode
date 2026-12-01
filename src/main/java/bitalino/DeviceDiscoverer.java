package bitalino;

import javax.bluetooth.*;
import java.util.Vector;

/**
 * Searches for BITalino devices that are near, by Bluetooth.
 */
public class DeviceDiscoverer implements DiscoveryListener {
    public Vector<RemoteDevice> remoteDevices=new Vector<RemoteDevice>(); //BITalino device found.
    DiscoveryAgent discoveryAgent; // Bluetooth agent that runs the search.
    public String deviceName; // Name of the device found.
    String inqStatus=null;

    /**
     * Creates the discoverer and starts a general Bluetooth.
     * If Bluetooth isn't available the error will show.
     */
    public DeviceDiscoverer(){
        try{
            LocalDevice localDevice=LocalDevice.getLocalDevice();
            System.err.println(LocalDevice.getLocalDevice());
            discoveryAgent=localDevice.getDiscoveryAgent();
            discoveryAgent.startInquiry(DiscoveryAgent.GIAC,this);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Called by Bluetooth for each device found.
     * Device is valid and kept only if it is called "bitalino".
     * @param remoteDevice, device found
     * @param cod class of device.
     */
    public void deviceDiscovered(RemoteDevice remoteDevice, DeviceClass cod){
        try{
            deviceName=remoteDevice.getFriendlyName(false);
            if(deviceName.equalsIgnoreCase("bitalino"))
            {
                remoteDevices.addElement(remoteDevice);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * Called by bluetooth when the search ends.
     * @param discType, how the search has ended.
     */
    public void inquiryCompleted(int discType){
        if(discType== DiscoveryListener.INQUIRY_COMPLETED){
            inqStatus="Scan completed.";
        }
        else if(discType==DiscoveryListener.INQUIRY_TERMINATED){
            inqStatus="Scan terminated.";
        }
        else if(discType==DiscoveryListener.INQUIRY_ERROR){
            inqStatus="Scan with errors.";
        }
    }

    public void servicesDiscovered(int trnasID, ServiceRecord[]serviceRecord){}
    public void serviceSearchCompleted(int transID, int rescCode){}
}
