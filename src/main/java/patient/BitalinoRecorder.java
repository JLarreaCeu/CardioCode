package patient;
import bitalino.BITalino;
import bitalino.BITalinoErrorTypes;
import bitalino.BITalinoException;
import bitalino.Frame;
import commonInfo.Patient;

import java.util.Random;

/**
 * Reads ECG samples form a real BITalino device or a simulated signal (test mode).
 */
public class BitalinoRecorder {

    public static final int SAMPLING_RATE=1000; //Sampling rate for all recordings, samples per second.
    private static final int EMG_CHANNEL=0; //analog channel where EMG sensor is connected (0=A1)
    private static final int ECG_CHANNEL=1; //analog channel where ECG sensor is connected (1=A2)

    public static final int EMG_ROW=0; //Row of the smaples array that holds the EMG
    public static final int ECG_ROW=1; //Row of the samples array that holds the ECG

    public static final String EMG_CHANNEL_NAME="A1"; //name of EMG channel as stored in recording.
    public static final String ECG_CHANNEL_NAME="A2"; //name of ECG channel as stored in recording.

    //Supply voltage of BITalino, in volts (to convert to mV)
    private static final double VCC=3.3; //Supply voltage of BITalino, in volts (to convert to mV)

    private static final double EMG_GAIN=1009;  //Gain of the BITalino EMG sensor (to convert to mV)
    private static final double ECG_GAIN=1100;  //Gain of the BITalino ECG sensor (to convert to mV)

    private static final double FAKE_BEAT_LENGTH=0.8; //Duration of one simulated heartbeat in normal rhythm in seconds (75 beats per minute)

    private static final double AF_MIN_BEAT_LENGTH=0.45; //Shortest simulated hertbeat in AF, in seconds.
    private static final double AF_MAX_BEAT_LENGTH=1.1; //Longest simulated hertbeat in AF, in seconds.

    private static final double FAKE_EMG_PERIOD=4.0; //Period of simulated muscle contraction in seconds
    private static final double FAKE_EMG_BURST=1.0; //Duration of each simulated muscle contraction in seconds.

    private final boolean testMode; //True if the recorder generate a simulted signal instead of using the device

    private final boolean simulateAF; //Treu if the simulated signal is atrial fibrilation instead od a normal rhythm.

    private final String macAdress; //MAC address of the BITalino device. Null in test mode.

    private BITalino bitalino; //Connection to real devide. Null in tst mode or when not recording.

    private long sampleCounter=0;//Number of simulated samples generated so far, used to biuld fake signal

    private long beatStart=0; //Sample where the current simulated heartbeat started.

    private double beatLength=FAKE_BEAT_LENGTH; //Length of simulated heartbeat, in seconds.

     private final Random random=new Random();  //Random generator used for noise and irregualr beats in AF


    /**
     * Creates a test recorder in test mode that simulates a normal ECG.
     */
    public BitalinoRecorder(){
        this(false);
    }

    /**
     * Creates a recorder in test mode, which generates a simulated ECG instead
     * of connectign to a device.
     * @param simulateAF, true to simulate atrial fibrillation. False, to simulate a normal rhythm.
     */
    public BitalinoRecorder(boolean simulateAF){
        this.testMode=true;
        this.simulateAF=simulateAF;
        this.macAdress=null;
    }

    /**
     * Creates a recorder that reads from a real BITalino device.
     * @param macAdress, MAC adress of device.
     */
    public BitalinoRecorder(String macAdress){
        this.testMode=false;
        this.simulateAF=false;
        this.macAdress=macAdress;
    }

    /**
     * Shows if the recorder is using a simualted signal or not.
     * @return true, if the recorder is in test mode.
     */
    public boolean isTestMode(){
        return testMode;
    }

    /**
     * Connect to the device and starts the acquisition ont he ECG channel. In test mode
     * it only resets the simulated singal.
     * @throws BITalinoException if the connection with the device fails.
     */
    public void start()throws BITalinoException{
        if(testMode){
            sampleCounter=0;
            beatStart=0;
            beatLength=nextBeatLength();
            return;
        }
        bitalino=new BITalino();
        bitalino.open(macAdress,SAMPLING_RATE);
        try{
            bitalino.start(new int[]{EMG_CHANNEL, ECG_CHANNEL});
        }catch (BITalinoException e){
            throw e;
        }catch(Throwable t){
            throw new BITalinoException(BITalinoErrorTypes.BT_DEVICE_NOT_CONNECTED);
        }
    }

    /**
     * Reads next block of ECG samples.
     * If it is test mode, it waits the same time as the real device does.
     * @param blockSize number of samples to read.
     * @return samples, array with ECG samples.
     * @throws BITalinoException if communication fails.
     * @throws InterruptedException if thread is interrupted in waiting mode.
     */
    public int[][] readBlock(int blockSize) throws BITalinoException,InterruptedException{
        int[][] samples=new int[2][blockSize];
        if(testMode){
            Thread.sleep(blockSize*1000L/SAMPLING_RATE);
            for(int i=0; i<blockSize;i++){
                samples[EMG_ROW][i]=fakeEmgSample();
                samples[ECG_ROW][i]=fakeEcgSample();
                sampleCounter++;
            }
        }else{
            Frame[] frames=bitalino.read(blockSize);
            for (int i=0; i<frames.length;i++){
                samples[EMG_ROW][i]=frames[i].analog[0]; //A1
                samples[ECG_ROW][i]=frames[i].analog[1]; //A2
            }
        }
        return samples;
    }

    /**
     * Stops acquistion and closes the connection with the devide.
     * It isn't working in test mode.
     * @throws BITalinoException if the device cannot be stopped or closed.
     */
    public void stop()throws BITalinoException{
        if(testMode||bitalino==null){
            return;
        }
        try{
            bitalino.stop();
        }finally{
            bitalino.close();
            bitalino=null;
        }
    }

    /**
     * Converts a raw ECG value to millivolts with BITalino ECG transfer function.
     * @param adcValue raw ECG value, beteween 0-1023
     * @return ECG value in millivolts.
     */
    public static double ecgToMillivolts(int adcValue){

        return(adcValue/1024.0-0.5)*VCC/ECG_GAIN*1000;
    }

    /**
     * Converts a raw ECG value to millivolts with BITalino EMG transfer function.
     * @param adcValue raw EMG value, beteween 0-1023
     * @return EMG value in millivolts.
     */
    public static double emgToMillivolts(int adcValue){

        return(adcValue/1024.0-0.5)*VCC/EMG_GAIN*1000;
    }

    /**
     * Generates the next sample of simulated ECG.
     * @return Simuated ECG value, between 0-1023.
     */
    private int fakeEcgSample() {
        double t=(sampleCounter-beatStart)/(double)SAMPLING_RATE;
        if(t>= beatLength){
            beatStart=sampleCounter;
            beatLength=nextBeatLength();
            t=0;
        }
        double value=512
                +wave(t,0.26,-30,0.010)    //Q WAVE
                +wave(t,0.25,300,0.012)    //R WAVE
                +wave(t,0.30,-60,0.010)   //S WAVE
                +wave(t,0.50,80,0.040)    //T WAVE
                +random.nextGaussian()*4; //noise
        if(simulateAF){
            double seconds=sampleCounter/(double)SAMPLING_RATE;
            value= value+8*Math.sin((2*Math.PI*6 *seconds));
        }else{
            value=value+wave(t,0.16,40,0.025); //P wave
        }
        return(int)Math.max(0,Math.min(1023,Math.round(value)));

    }

    /**
     * Generates the next sample of simulated EMG.
     * @return Simulated ECG value, between 0-1023.
     */
    private int fakeEmgSample(){
        double seconds=sampleCounter/(double)SAMPLING_RATE;
        boolean contraction=(seconds%FAKE_EMG_PERIOD)<FAKE_EMG_BURST;
        double amplitude=contraction?120:6;
        double value=512+random.nextGaussian()*amplitude;
        return(int)Math.max(0,Math.min(1023,Math.round(value)));

    }

    /**
     * Chooses the length of the next simulated heartbeat.
     * @return length of heartbeat in seconds.
     */
    private double nextBeatLength() {
        if(simulateAF){
            return AF_MIN_BEAT_LENGTH+random.nextDouble()*(AF_MAX_BEAT_LENGTH-AF_MIN_BEAT_LENGTH);
        }
        return FAKE_BEAT_LENGTH;
    }

    /**
     * Calculates the value of bell-shaped (Gaussian) wave at given time
     * @param t time within the heartbeat, in seconds
     * @param center time where the wave reaches its peak, in seocnds
     * @param amplitude height of the peak (negative for a downward value)
     * @param width how wide the wave is, in seconds
     * @return value of wave at time t
     */

    private double wave(double t, double center,double amplitude, double width) {
        double x=(t-center)/width;
        return amplitude*Math.exp(-x*x/2);
    }

}

