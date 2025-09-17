package main.java;

import java.util.ArrayList;
import java.util.Collections;

public class GreyWolf {
    ReadInput ri; 

    ArrayList<Solution> pack; 
    Solution alpha;
    Solution beta;
    Solution delta;

    final int PACK_SIZE = 20;

    final double alpha_influence = 0.3;
    final double beta_influence = 0.15;
    final double delta_influence = 0.1;
    
    
    
    public GreyWolf(ReadInput ri) {
        pack = new ArrayList<Solution>();

        for(int i = 0; i <PACK_SIZE; i++) {
            pack.add(new Solution(ri, true));
        }
    }

    public void hunt_once() {
        //compute all fitnesses and rank them 
        for(int i = 0; i<pack.size(); i++) {
            pack.get(i).fitness();
        }
        Collections.sort(pack, Collections.reverseOrder());


        //alpha, beta, delta are the top 3 solutions
        alpha = pack.get(0);
        beta = pack.get(1);
        delta = pack.get(2);

        //move top few towards alpha 
        beta.moveTowards(alpha, alpha_influence, alpha_influence/100);
        beta.fitness();

        delta.moveTowards(alpha, alpha_influence, alpha_influence/100);
        delta.moveTowards(beta, beta_influence, beta_influence/100);
        delta.fitness();

        for(Solution s : pack.subList(2, pack.size())) {
            s.moveTowards(alpha, alpha_influence, alpha_influence/200);
            s.moveTowards(beta, beta_influence, beta_influence/125);
            s.moveTowards(delta, delta_influence, delta_influence/100);
            if(s.fitness() == -1) {
                //this prunes the least viewed caches first until the cache is back within the appropriate capacity
                s.boundaryCheck();
            }
        }

        Collections.sort(pack, Collections.reverseOrder());

        
        //System.out.println(pack.get(0).fitness + " " + pack.get(1).fitness + " " + pack.get(2).fitness);
        
        
    }

    public Solution hunt_n_times(int n) {
        System.out.println("Starting grey wolf algorithm...");
        for(int i = 0; i<n; i++) {
            hunt_once();
        }

        //compute all fitnesses and rank them 
        for(int i = 0; i<pack.size(); i++) {
            pack.get(i).fitness();
        }

        Collections.sort(pack, Collections.reverseOrder());
        alpha = pack.get(0);

        System.out.println("Best Grey Wolf solution found as " + alpha.fitness);
        return alpha;
    }
}
