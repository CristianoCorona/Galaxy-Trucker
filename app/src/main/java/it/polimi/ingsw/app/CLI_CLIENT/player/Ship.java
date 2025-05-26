package it.polimi.ingsw.app.CLI_CLIENT.player;

import it.polimi.ingsw.app.CLI_CLIENT.component.Component;

import java.util.*;

public class Ship {
    private final List<List<Optional<Component>>> grid;
    private final ArrayList<Optional<Component>> sideboard;

    private final boolean[][] constraints;


    public Ship(boolean[][] constraints) {
        int rows=5 , cols=7;
        grid = new ArrayList<>(rows);
        for (int i = 0; i < rows; i++) {
            List<Optional<Component>> row = new ArrayList<>(cols);
            for (int j = 0; j < cols; j++) {
                row.add(Optional.empty());
            }
            grid.add(row);
        }
        this.constraints=constraints;
        sideboard = new ArrayList<>(Collections.nCopies(2,null));
    }

    //place or remove a component
    public void setComponent(int row, int col,Optional <Component> component) {
        grid.get(row).set(col, component);
    }

    public Optional<Component> getComponent(int row, int col) {
        return grid.get(row).get(col);
    }

    public ArrayList<Optional<Component>> getSideboard() {
        return new ArrayList<>(sideboard);
    }

    public void componentToSideboard(Component component) {
        if (sideboard.getFirst().isPresent() && sideboard.get(1).isPresent());
        if(sideboard.getFirst().isEmpty()) sideboard.set(0,Optional.of(component));
        else sideboard.set(1,Optional.of(component));
    }

    public Component componentFromSideboard(int i) {
        if(sideboard.get(i).isEmpty()) ;
        Component result = sideboard.get(i).get();
        sideboard.set(i,Optional.empty());
        return result;
    }

    //public int getFirstRowIndex() {return  firstRowIndex;}
    //public int getFirstColIndex() {return  firstColIndex;}

    public Optional<Component> getFromGrid(int row, int col){
        return grid.get(row).get(col);
    }

    public int getGridRowLength(){return grid.getFirst().size();}
    public int getGridColLength(){return grid.size();}

    public boolean[][] getConstraints(){return constraints;}

    /* no need in CLI, use only setComponent
    public void weldComponent(Component component, int row, int col) {

        component.setPosition(row,col);
        grid.get(row).set(col,Optional.of(component));

        //insertion in the map
        String code = component.getComponentCode();

        //todo:controllare se effettivamente serva
        if(!components_map.containsKey(code))
            components_map.put(code,new ArrayList<Component>());
        components_map.get(code).add(component);
        return;
    }
    */


}
