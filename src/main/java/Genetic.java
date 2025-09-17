package main.java;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;

public class Genetic {
    final int PARENT_POOL_SIZE = 100;
    double mutation_chance;
    final double CROSSOVER_CHANCE = 0.4;
    final int GENE_POOL_ADDITIONS = 20; 
    
    ArrayList<Solution> gene_pool;
    Solution best_solution;

    public Genetic(ReadInput ri) {
        gene_pool = new ArrayList<Solution>(PARENT_POOL_SIZE);
        mutation_chance = 1.0/( (double) ri.get_num_caches() * (double) ri.get_num_videos());

        for(int i = 0; i<PARENT_POOL_SIZE; i++) {
            //random solution generation has a small chance of putting a video in a cache, will run repeatedly until a viable solution is created
            gene_pool.add(new Solution(ri, true));
        }
    }

    public void evolve_one_generation(double crossover_chance, double mutation_chance) {        
        //get average fitness for mutating
        double averageFitness = 0.0;
        for(Solution s : gene_pool) {
            averageFitness += s.fitness();
        }
        averageFitness = averageFitness/gene_pool.size();

        //mutate all and get scores
        //mutation rate is halved for the top half of the gene pool 
        for(int i = 0; i<gene_pool.size(); i++) {
            if(gene_pool.get(i).fitness > averageFitness) {
                gene_pool.get(i).mutate(mutation_chance/2);  
            } else {
                gene_pool.get(i).mutate(mutation_chance);
            }
            
            if (gene_pool.get(i).fitness() == -1) {
                gene_pool.get(i).boundaryCheck();
            }

            gene_pool.get(i).fitness();
            
        }

        //add random new solutions to introduce genetic variety
        for(int i = 0; i<GENE_POOL_ADDITIONS; i++) {
            gene_pool.add(new Solution(gene_pool.get(0).ri, true));
        }
                

        //crossover on parent pool 
        for(int i = 0; i<PARENT_POOL_SIZE; i+=2) {
            if(Math.random() < crossover_chance) {
                //System.out.println("Crossing over");
                Solution[] children = Solution.crossOverSolutions(gene_pool.get(i), gene_pool.get(i+1));
                gene_pool.add(children[0]);
                gene_pool.add(children[1]);
            }
        }

        //System.out.println(gene_pool.size()-PARENT_POOL_SIZE);
        //get scores of all solutions
        for(int i = 0; i<gene_pool.size(); i++) {
            gene_pool.get(i).fitness();
        }

        //get top few
        Collections.sort(gene_pool, Collections.reverseOrder());
        ArrayList<Solution> fittest = new ArrayList<Solution>(gene_pool.subList(0, PARENT_POOL_SIZE));

        //cull gene pool to just the best
        gene_pool = new ArrayList<Solution>(fittest);


        //sort again
    }

    public Solution evolve_n_generations(int n) {    
        System.out.println("Starting genetic algorithm...");
        for(int i = 1; i<=n; i++) {
            //Util.mutationCurve((double) i / (double) n) * 
            evolve_one_generation(CROSSOVER_CHANCE, mutation_chance);
        }

        best_solution=gene_pool.get(0);

        System.out.println("Best genetic solution found as " + best_solution.fitness);
        return best_solution;
    }
}
