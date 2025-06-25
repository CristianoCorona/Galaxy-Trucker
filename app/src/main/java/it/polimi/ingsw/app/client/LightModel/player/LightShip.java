package it.polimi.ingsw.app.client.LightModel.player;

import it.polimi.ingsw.app.client.LightModel.component.LightCabin;
import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightConnector;
import it.polimi.ingsw.app.client.LightModel.component.LightType;
import it.polimi.ingsw.app.server.exceptions.InvalidSpaceExc;
import it.polimi.ingsw.app.server.model.components.Cabin;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.components.Type;
import it.polimi.ingsw.app.server.model.components.connectors.Connector;
import it.polimi.ingsw.app.server.model.components.connectors.UniversalPipe;

import java.util.*;

public class LightShip { //TODO: sincronizzare su risorsa
    private final List<List<Optional<LightComponent>>> grid;
    private final ArrayList<Optional<LightComponent>> sideboard;

    private final boolean[][] constraints;

    private final int firstRowIndex=5; //cardboard coordinates don't start from 0
    private final int firstColIndex=4;

    private final HashMap<String,ArrayList<LightComponent>> components_map = new HashMap<>();


    public LightShip(boolean[][] constraints) {
        int rows=5 , cols=7;
        int starting_row=((rows - (rows%2))/2);
        int starting_col=((cols - (cols%2))/2);
        grid = new ArrayList<>(rows);
        for (int i = 0; i < rows; i++) {
            List<Optional<LightComponent>> row = new ArrayList<>(cols);
            for (int j = 0; j < cols; j++) {
                row.add(Optional.empty());
            }
            grid.add(row);
        }
        this.constraints=constraints;
        LightConnector[] conn = new LightConnector[4];
        for (int i = 0; i < 4; i++) {
            conn[i] =  LightConnector.UNIVERSAL_PIPE;
        }

        LightComponent starting_cabin=new LightCabin(conn); //TODO use the actual starting cabin code!
        try{
            weldComponent(starting_cabin,starting_row,starting_col);
        }
        catch (InvalidSpaceExc e){
            System.out.println(e.getMessage());
        }
        sideboard = new ArrayList<>(Collections.nCopies(2,Optional.empty()));
    }
    /*
    //place or remove a component
    public void setComponent(int row, int col,LightComponent component) {
        if(component==null){
            grid.get(row).set(col, Optional.empty());
            return;
        }
        grid.get(row).set(col, Optional.of(component));
    }*/

    public void destroyComponent(int row, int col) {
        LightComponent target = getFromGrid(row,col).get();
        //LifeSupport -> aliens might die
        if(target.getComponentCode().equals("LifeSupportSystem")){ //I need to check whether there is an Alien that cannot live anymore
            LightType type =  target.getType();
            for(LightComponent cabin : components_map.get("Cabin")){
                if(cabin.getType().equals(type)&&!(cabin.getPrimaryInfo()==0)){ //check if it's still alive
                    boolean foundSupport = false;
                    for (Orientation orientation : Orientation.values()) {
                        Optional<LightComponent> neighbour = cabin.getNeighbor(this, orientation);
                        if (neighbour.isPresent() && neighbour.get().getComponentCode().equals("LifeSupportSystem")) {
                            LightComponent support = neighbour.get();
                            if(support.getType().equals(type) && (support.getComponentID()!=target.getComponentID())){ //it has to be a DIFFERENT LifeSupport
                                foundSupport = true;
                                break;
                            }
                        }
                    }
                    if(!foundSupport) { //the alien is dead
                        cabin.removeUnit(1);
                    }
                }
            }
        }
        String code = target.getComponentCode();
        components_map.get(code).remove(target);
        //if the list is now empty, I can destroy it
        if(components_map.get(code).isEmpty()){
            components_map.remove(code);
        }
        //remove from grid
        grid.get(row).set(col,Optional.empty());
    }

    public Optional<LightComponent> getComponent(int row, int col) {
        return grid.get(row).get(col);
    }

    public ArrayList<Optional<LightComponent>> getSideboard() {
        return new ArrayList<>(sideboard);
    }

    public void componentToSideboard(LightComponent component, int index) {
        sideboard.set(index, Optional.of(component));
    }

    public LightComponent componentFromSideboard(int i) {
        if(sideboard.get(i).isEmpty()) ;
        LightComponent result = sideboard.get(i).get();
        sideboard.set(i,Optional.empty());
        return result;
    }

    //public int getFirstRowIndex() {return  firstRowIndex;}
    //public int getFirstColIndex() {return  firstColIndex;}

    public Optional<LightComponent> getFromGrid(int row, int col){
        return grid.get(row).get(col);
    }

    public int getGridRowLength(){return grid.getFirst().size();}
    public int getGridColLength(){return grid.size();}

    public boolean[][] getConstraints(){return constraints;}

    public int equipeWithHumans(){
        int count = 0;
        for (LightComponent c: components_map.get("Cab")){
            c.setPrimaryInfo(Type.HUMAN.ordinal());
            count+=2;
        }
        return count;
    }

    public HashMap<String,ArrayList<LightComponent>> getComponents_map() { return components_map;}

    public void weldComponent(LightComponent component, int row, int col) {
        component.setPosition(row,col);
        grid.get(row).set(col,Optional.of(component));

        //insertion in the map
        String code = component.getComponentCode();

        if(!components_map.containsKey(code))
            components_map.put(code,new ArrayList<LightComponent>());
        components_map.get(code).add(component);
    }



}
