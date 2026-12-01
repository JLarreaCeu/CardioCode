package patient;

import java.io.IOException;

/**
 * One monitoring session, reads EMG and ECG from Bitalino Recorder until it ends,
 */
public class RecordingSession implements Runnable{

    /**
     * Receives what happens during the recording.
     */
    public interface Listener {

        /**
         * Called every time a block of samples is read.
         * @param samples samples ecg values of the block
         * @throws IOException if block cannot be sent.
         */
        void onBlock(int[][] samples) throws IOException;

        /**
         * Called once when recording ends.
         * @param totalSamples number of samples recorded
         * @param error
         */
        void onFinished(int totalSamples, Exception error);
    }

    private static final int BLOCK_SIZE=BitalinoRecorder.SAMPLING_RATE/10; //Number of samples read each time: 0.1s.

    private final BitalinoRecorder recorder;//Recorder used to get ECG

    private final int durationSeconds;//Maximum duration in seconds

    private final Listener listener; //Receives each block and the end of the recording.

    private volatile boolean stopRequested=false; //True when stop() is asked.
    private volatile boolean running=false; //True while session thread is running.
    private volatile int sampleCount=0; //Number of samples recorded.

    /**
     * Creates a recording session. It doesn't start until it is run in a thread
     * @param recorder
     * @param durationSeconds duration in seconds
     * @param listener receives each blocks of samples and end of recording.
     */
    public RecordingSession(BitalinoRecorder recorder, int durationSeconds,Listener listener){
        this.recorder=recorder;
        this.durationSeconds=durationSeconds;
        this.listener=listener;
    }

    /**
     * Body of thread: starts recorder, reads and gives over blocks until end condition reached.
     */
    @Override
    public void run(){
        running=true;
        Exception error=null;
        long maxSamples=(long) durationSeconds*BitalinoRecorder.SAMPLING_RATE;
        try{
            recorder.start();
            while(!stopRequested&&!isDurationReached(maxSamples)){
                int[][]block=recorder.readBlock(BLOCK_SIZE);
                block=cutToDuration(block,maxSamples);
                listener.onBlock(block);
                sampleCount=sampleCount+ block[0].length;
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
            error=e;
        }catch(Exception e){
            error=e;
        }finally{
            try{
                recorder.stop();
            }catch(Exception e){
                if(error==null){
                    error=e;
                }
            }
            running=false;
            listener.onFinished(sampleCount,error);
        }
    }

    /**
     * Asks session to stop. Current block is finished and session will end.
     */
    public void stop(){
        stopRequested=true;
    }

    /**
     * Tells if session is running
     * @return true if it is running.
     */
    public boolean isRunning(){
        return running;
    }

    /**
     * Return number of samples recorded at the moment.
     * @return number of samples per channel.
     */
    public int getSampleCount(){
        return sampleCount;
    }

    /**
     * Return how long has been recorded at the moment
     * @return recorded time in seconds.
     */
    public double getRecorderSeconds(){
        return sampleCount/(double)BitalinoRecorder.SAMPLING_RATE;
    }

    /**
     * Checks if the maximum duration has been reached.
     * @param maxSamples, number of samples that correspond to maximum duration.
     * @return true if enough samples have been recorded.
     */
    private boolean isDurationReached(long maxSamples){
        if(durationSeconds<=0){
            return false;
        }
        return sampleCount>= maxSamples;
    }

    /**
     * Cuts last block so that the recording does not go over the maximum duration.
     * @param block, block of samples just read.
     * @param maxSamples, number of samples that correspond to maximum duration.
     * @return the same block if it fits.
     */
    private int[][] cutToDuration(int[][]block, long maxSamples){
        if(durationSeconds<=0){
            return block;
        }
        long remaining=maxSamples-sampleCount;
        if(block[0].length<=remaining){
            return block;
        }

        int n=(int) remaining;
        int[][]cut=new int[block.length][n];
        for(int row=0;row<block.length;row++) {
            System.arraycopy(block[row], 0, cut[row], 0, n);
        }
        return cut;
    }
}
