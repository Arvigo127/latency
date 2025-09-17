package main.java;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Solution implements Comparable<Solution>{
    int[][] solution; 
    double total_video_requests;
    double fitness; 
    Map<Integer, Integer> cache_capacities; //maps cache -> capacity
    ReadInput ri; 
    VideoRequestsPair[] video_requests;

    public Solution(ReadInput ri, boolean random) {
        this.ri = ri; 
        cache_capacities = new HashMap<Integer, Integer>(); 

        if(random) {
            this.solution = Util.generateRandomSolution(ri.get_num_caches(), ri.get_num_videos());
            while (fitness() == -1) {
                this.solution = Util.generateRandomSolution(ri.get_num_caches(), ri.get_num_videos());
            }
        } else {
            this.solution = Util.generateEmptySolution(ri.get_num_caches(), ri.get_num_videos());
            this.fitness = 0; 
        }

        //when boundary checking later I prefer to remove videos with less total requests first, this gets a sorted array
        //of all of the videos by how many requests there are. 
        this.video_requests = new VideoRequestsPair[ri.get_num_videos()];
        for(int i = 0; i<video_requests.length; i++) {
            video_requests[i] = new VideoRequestsPair(i);
        }
        //adding all requests from the data
        for(Map.Entry<String, Integer>  entry : ((Map<String, Integer>)ri.data.get("video_ed_request")).entrySet()) {
    		//parse info about request (source, video, number of requests)
    		String[] key = entry.getKey().split(",");
    		int num_requests = entry.getValue();

            //video, endpoint = num_requests
    		int video = Integer.valueOf(key[0]);

            video_requests[video].addRequests(num_requests);
        }
        Arrays.sort(this.video_requests);
        
        this.total_video_requests = -1; 
    }

    public Solution(Solution s) {
        this.solution = Util.deepCopySolution(s.solution);
        this.ri = s.ri;
        this.fitness = s.fitness;
        this.total_video_requests = s.total_video_requests;
        this.video_requests = s.video_requests;

        this.cache_capacities = s.cache_capacities;
    }

    @Override
    public int compareTo(Solution o) {
        return Double.compare(this.fitness, o.fitness);
    }

    public int getNumVideo() {
        return ri.get_num_videos();
    }

    public int getNumCaches() {
        return ri.get_num_caches();
    }

    public double fitness() {
        Map<String, Object> data = ri.data;
    	//check if videos fit into each cache 
    	for(int row = 0; row<solution.length; row++) {
    		int total = 0; 
    		for(int point = 0; point<solution[row].length; point++) {
    			total += solution[row][point] * ((int[])data.get("video_size_desc"))[point];
    		}
    		
    		if (total > ((Integer) data.get("cache_size"))) {
    			//System.out.println("Cache " + row+1 + " overloaded with total " + total); 
    			return -1; 
    		}

            cache_capacities.put(row, total);
    	}
    	
    	//if all the caches are not too full, compute fitness
    	double fitness = 0.0; 
    	double requests = 0.0; 
    	
    	
    	//iterate through all requests for videos
    	for(Map.Entry<String, Integer>  entry : ((Map<String, Integer>)data.get("video_ed_request")).entrySet()) {
    		
    		//parse info about request (source, video, number of requests)
    		String[] key = entry.getKey().split(",");
    		int num_requests = entry.getValue();

            //video, endpoint = num_requests
    		int video = Integer.valueOf(key[0]);
    		int endpoint = Integer.valueOf(key[1]);
    		int endpoint_latency = ((List<Integer>) data.get("ep_to_dc_latency")).get(endpoint);
    		int best_cache_latency = endpoint_latency; 
    		
    		//check if the caches have the video that is requested, if so compute the difference in latency from the datacenter
    		for(int cache=0; cache<solution.length; cache++) {
    			if(solution[cache][video] == 1) {
    				//cache latency is stored as datacenter latency + 1 if the cache is not connected, otherwise as the actual latency. 
    				int cache_latency = ((List<List<Integer>>) data.get("ep_to_cache_latency")).get(endpoint).get(cache); 
    				
    				if (cache_latency < best_cache_latency) {
    					best_cache_latency = cache_latency;
    				}
    			}
    		}
    		
    		fitness += (endpoint_latency-best_cache_latency)*num_requests;
    		requests += num_requests;    		
    	}
    	
    	    	
        this.fitness = (fitness/requests)*1000; 
        this.total_video_requests = requests;

    	return (fitness/requests)*1000; 
    }

    /**
     * {@summary} This method computes the effect of caching one specific video in one specific cache. Not that it does not actually implement the change, only returns the potential gain from doing so.
     * @param toggled_to_on - whether this specific cache/video combination has been toggled on or off
     * @return double - Returns the fitness of the solution considering this change
     * 
     */
    public double fitness_target(int video, int cache, boolean toggled_to_on) {
        if(toggled_to_on) {
            if(cache_capacities.get(cache)+ ((int[])ri.data.get("video_size_desc"))[video]> ((Integer) ri.data.get("cache_size"))) {
                return -1;
            }

            double gain = 0;
            for(int endpoint = 0; endpoint<(Integer) ri.data.get("number_of_endpoints"); endpoint++) {
                //get requests for that video from thta endpoint
                int endpoint_video_requests;
                try {
                    //not all endpoints will be requesting a given video, in which case this will have an error
                    endpoint_video_requests = ((Map<String, Integer>) ri.data.get("video_ed_request")).get( (String.valueOf(video))  + "," + (String.valueOf(endpoint)));
                } catch (Exception e) {
                    continue;
                }
                

                int endpoint_latency = ((Map<String, Integer>) ri.data.get("video_best_latency")).get( (String.valueOf(video))  + "," + (String.valueOf(endpoint)));
                int cache_latency = ((List<List<Integer>>) ri.data.get("ep_to_cache_latency")).get(endpoint).get(cache); 
                
                //compute latency change with cache
                if(cache_latency < endpoint_latency) {
                    gain += (endpoint_latency-cache_latency) * endpoint_video_requests;
                }
                
            }

            gain = (gain/total_video_requests) * 1000;
            
            return fitness+gain;
             
        } else {
            //you'll never have gain from removing video from cache
            return 0; 
        } 
    }
    
    /**
	 * {@summary} A best_latency map was added to determine which cache yields the best improvement for a video. Otherwise most algorithms will try to add every video to every single cache, even if this is unnecessary and might prevent other videos from being cached.
	 * @author Henry Synnott
	 */
    public void udpate_best_latency(int video, int cache) {
        for(int endpoint = 0; endpoint<(Integer) ri.data.get("number_of_endpoints"); endpoint++) {
            int cache_latency = ((List<List<Integer>>) ri.data.get("ep_to_cache_latency")).get(endpoint).get(cache); 
            ((Map<String, Integer>) ri.data.get("video_best_latency")).put( (String.valueOf(video))  + "," + (String.valueOf(endpoint)), cache_latency);
        }
    }

    /**
     * {@summary} Toggles a given cache/video pair, updating the cache capacities map appropriately
     * @author Henry Synnott
     * @return boolean - returns true if the given entry was toggled to on, otherwise false
     */
    public boolean toggle_video(int cache, int video) {
        if(solution[cache][video] == 0) {
            solution[cache][video] = 1; 
            cache_capacities.replace(Integer.valueOf(cache), Integer.valueOf(cache_capacities.get(cache) + ((int[])ri.data.get("video_size_desc"))[video]));
            return true;
        } else {
            solution[cache][video] = 0;
            cache_capacities.replace(Integer.valueOf(cache), Integer.valueOf(cache_capacities.get(cache) - ((int[])ri.data.get("video_size_desc"))[video]));
            return false;
        }
    }

    /**
     * {@summary} Mutates a random cell within a solution 
     * @param mutation_chance double - the chance that a mutation will occur
     */
    public void mutate(double mutation_chance) {
        for(int i = 0; i<solution.length; i++) {
            for(int j = 0; j<solution[0].length; j++) {
                //check if random mutation should occur
                if(Math.random() < mutation_chance) {

                    //mutate a random cache/video pair to avoid it prioritizing earlier videos 
                    int video = (int) (Math.random()*getNumVideo());
                    int cache = (int) (Math.random()*getNumCaches());
                    
                    toggle_video(cache, video);
                }
            }
        }
    }

    /**
    *{@summary} cross over the first half a solutions caches with another's
    *@author Henry Synnott
    */
    public static Solution[] crossOverSolutions(Solution p1, Solution p2) {
        Solution[] children = new Solution[2];

        children[0] = new Solution(p1);
        children[1] = new Solution(p2);

        for(int i = 0; i<p1.solution.length; i++) {
            if(i < (p1.solution.length/2)) {
                p1.solution[i] = p2.solution[i];
                p1.cache_capacities.replace(i, p2.cache_capacities.get(i));
            } else {
                p2.solution[i] = p1.solution[i];
                p2.cache_capacities.replace(i, p1.cache_capacities.get(i));
            }
        }

        return children;
    }

    /**
     * {@summary} Will iterate through all cache capacities and find caches that are overflowing. It will then remove videos in order of least requests -> most until the cache is back within capacity
     * @author Henry Synnott
     */
    public void boundaryCheck() {
        for(int cache = 0; cache<getNumCaches(); cache++) {
            int video_index = 0; 
            while(cache_capacities.get(cache) > ((Integer) ri.data.get("cache_size"))) {
                //video requests has a sorted lists of how many times each video is requested
                //so this will removed videos that are least requested first
                int bad_video = video_requests[video_index].video_id;
                if(solution[cache][bad_video] == 1) {
                    toggle_video(cache, bad_video);
                }
                video_index++; 
            }
        }
    }

    /**
     * {@summary} Makes this solution slightly closer to another solution
     * @param leader Solution - the other solution to follows
     * @param influence double - The chance that on cells that don't match, that this solution will toggle to be like the leader
     * @param negative_influence double - The chance that on cells that do match, that this solution will "go it's own way" and change to differ from the leader
     */
    public void moveTowards(Solution leader, double influence, double negative_influence) {
        for(int cache = 0; cache < leader.solution.length; cache++) {
            for(int video = 0; video<leader.solution[0].length; video++) {
                if(solution[cache][video] != leader.solution[cache][video]) {
                    if(Math.random() < influence) {
                        //if it's good to go, mutate video into cache
                        toggle_video(cache, video);
                    }
                } else {
                    //move away from given wolf
                    if(Math.random() < negative_influence) {
                        toggle_video(cache, video);
                    }
                }
            }
        }
    } 
    
    
}
