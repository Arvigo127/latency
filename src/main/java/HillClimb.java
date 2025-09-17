package main.java;

import java.io.IOException;

public class HillClimb {
	ReadInput ri; 
	Solution solution;
	
	public HillClimb(ReadInput ri) {
		this.ri = ri; 
		
		solution = new Solution(ri, true);
		//while(ri.fitness(solution) == -1) {
		//	solution = Util.generateRandomSolution(ri.get_num_caches(), ri.get_num_videos());
		//}
		solution.fitness();
	}
	
	
	/**
	 * {@summary} climbThatHill - Performs one run of the hill climbing optimization, adding one cache and removing one cache every possible
	 * 
	 * @return	double - the degree to which the fitness of the best solution found has changed if any. A 0 indicates local maxima has been reached.
	 * @author Henry Synnott
	 */
	public double climbThatHill() {
		Solution current_solution = new Solution(solution);
		
		Solution testing_solution = new Solution(solution);

		int best_cache_change = -1;
		int best_video_change = -1;
		
		for(int cache = 0; cache<current_solution.getNumCaches(); cache++) {
			for(int video = 0; video < current_solution.getNumVideo(); video++) {				
				//change one value in the testing solution at a time
				boolean toggled = testing_solution.toggle_video(cache, video);
				
				//if the testing solution has a better fitness, make that the current best
				double new_fitness = testing_solution.fitness_target(video, cache, toggled);
								
				if(new_fitness != -1 && new_fitness > current_solution.fitness) {
					current_solution = new Solution(testing_solution);
					current_solution.fitness = new_fitness;
					best_cache_change = cache;
					best_video_change = video;
					
				}

				//reset solution to isolate changes
				testing_solution.toggle_video(cache, video);
			}
		}

		double change_in_fitness = current_solution.fitness - solution.fitness; 

		if(best_cache_change != -1) {
			current_solution.udpate_best_latency(best_video_change, best_cache_change);
		}

		solution = new Solution(current_solution);
		return change_in_fitness;
	}
	
	
	public void generateSolution() {
		System.out.println("Starting hill climb...");
		//System.out.println(ri.get_num_caches() + " " + ri.get_num_videos());
		//Util.printSolution(solution);
		int count = 0; 
		while(climbThatHill() != 0) {
			//System.out.println("Running iteration: " + count++);
		}
		System.out.println("Best hill climb solution found as : " + solution.fitness);
		//Util.printSolution(solution.solution);
	}
	
}
