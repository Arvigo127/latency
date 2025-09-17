package main.java;

public class Util {
    public static int[][] deepCopySolution(int[][] solution) {
        int[][] copy = new int[solution.length][solution[0].length];
        
        for(int row = 0; row<solution.length; row++) {
            for(int column = 0; column<solution[0].length; column++) {
                copy[row][column] = solution[row][column];
            }
        }

        return copy; 
    }
    
    public static void printSolution(int[][] solution) {
    	for(int row = 0; row<solution.length;row++) {
    		for(int column = 0; column<solution[0].length; column++) {
    			System.out.print(solution[row][column] + " ");
    		}
    		System.out.println();
    	}
    }

	public static int[][] generateRandomSolution(int num_caches, int num_videos) {
        int[][] result = new int[num_caches][num_videos];
		double chance = 2.5 / ((double) num_videos);
    	for(int row = 0; row<result.length;row++) {
    		for(int column = 0; column<result[0].length; column++) {
    			result[row][column] = Math.random() < chance ? 1 : 0; 
    		}
    	}
    	
    	return result;
    }

    public static int[][] generateEmptySolution(int num_caches, int num_videos) {
        int[][] result = new int[num_caches][num_videos];
    	for(int row = 0; row<result.length;row++) {
    		for(int column = 0; column<result[0].length; column++) {
    			result[row][column] = 0; 
    		}
    	}
    	
    	return result;
    }

	//accepts a value from 0<x<=1
	//output value from 0.0476 <= p < 1
	public static double mutationCurve(double x) {
		if(x <= 0 || x > 1) {
			return -1; 
		}

		return ((1 / (x+0.5)) - 0.6) / 1.4;
	}

    
}
