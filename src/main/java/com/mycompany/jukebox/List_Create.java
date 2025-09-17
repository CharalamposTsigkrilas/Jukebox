/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.jukebox;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 *
 * @author it2021101 it2021132 it2021143
 */
public class List_Create {
    
    //The 2 ArrayLists that we fill and pass them to the Jukebox class.
    private ArrayList<File> mp3SongsPath = new ArrayList<File>();
    private ArrayList<String> mp3Songs = new ArrayList<String>();
    
    //The list is been created from a single mp3.
    public void listFromMp3(String input, File path){
        mp3SongsPath.add(path);
        mp3Songs.add(input.substring(input.lastIndexOf("\\")+1));
    }
    
    //The list is been created from an m3u.
    public void listFromM3u(String input){
        File path;
        try{
            /*With BufferedReader we read the m3u file and with readLine we 
              read each line of the m3u file and we assign it into a String.*/
            BufferedReader bfReader = new BufferedReader(new FileReader(input));
            String stringLine=bfReader.readLine();
                            
            System.out.println("\nUnrecognized files:\n");
            
            //Reading each line until the line is null.            
            while(stringLine != null){
                //Cheking that the line is not a comment and it's an mp3 file.
                if(!stringLine.startsWith("#") && stringLine.endsWith(".mp3")){
                    
                    /*If it's an mp3 we assign it into the 'path'
                       and adding it into the arraylist of mp3s.*/
                    path=new File(stringLine);

                    mp3SongsPath.add(path);
                    mp3Songs.add(stringLine.substring(stringLine.lastIndexOf("\\")+1));

                }else{
                    //If not we print the line (as an unrecognized file).
                    System.out.println(stringLine);
                }
                //Read next line.
                stringLine=bfReader.readLine();
            }
            //At the end we should close the reader.
            bfReader.close();
                        
            System.out.println();
                        
        }catch(IOException e){
            System.err.println("\nIO Exception: "+e.getMessage());
        }
    }
    
    //The list is been created from a folder.
    public void listFromFolder(File path){
        System.out.println("\nUnrecognized files:\n");
        
        //At the folder we cheking every single file if it's an mp3.
        for(File f : path.listFiles()){
            if(f.getName().endsWith(".mp3")){
                //If it's an mp3 we add it to the list.
                mp3SongsPath.add(new File(path+"/"+f.getName()));
                mp3Songs.add(f.getName());
                            
            }else{
                //If not we print it (as an unrecognized file).
                System.out.println(f.getName());
            }
        }
        System.out.println();
    }
    
    //Returnnig the 2 ArrayLists with the getters.
    public ArrayList<File> getMp3SongsPath() {
        return mp3SongsPath;
    }

    public ArrayList<String> getMp3Songs() {
        return mp3Songs;
    }
}