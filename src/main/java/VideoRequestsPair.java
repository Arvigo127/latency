package main.java;

public class VideoRequestsPair implements Comparable<VideoRequestsPair>{
    int num_requests;
    int video_id;

    public VideoRequestsPair(int id) {
        video_id = id;
        num_requests = 0; 
    }

    public void addRequests(int requests) {
        num_requests += requests;
    }



    @Override
    public int compareTo(VideoRequestsPair o) {
        return Integer.compare(num_requests, o.num_requests);        
    }
    
}
