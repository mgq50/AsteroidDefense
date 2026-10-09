/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cs321team1.asteroiddefense;

/**
 *
 * @author mboyer
 */
//last editor: Micah Alhorn
//last edit date: 10.9.26
//edit reason: build class
public class Spaceship extends Entity{
    int RightXBound;
    int LeftXBound;
    //constructor
    public Spaceship(int x, int y, int velocity,int RightXBoundVal,int LeftXBoundVal){
        xPosition = x;
        yPosition = y;
        speed = velocity;
        radius = 0;
        LeftXBound = LeftXBoundVal;
        RightXBound = RightXBoundVal;
    }
    // getters and setters
    public void setXPosition(int x){
        xPosition = x;
    }
    public int getXPosition(){
        return xPosition;
    }
    public void setYPosition(int y){
        yPosition = y;
    }
    public int getYPosition(){
        return yPosition;
    }
    public void setSpeed(int vel){
        speed = vel;
    }
    public int getSpeed(){
        return speed;
    }
    /* don't need for Spaceship class
    public void setRadius(int r){
        radius = r;
    }
    public int getRadius(){
        return radius;
    }
    */
    public int move(boolean LeftRightBool){
        if (LeftRightBool == true)
        {
            xPosition += speed;
            if (xPosition >= RightXBound){
                xPosition = RightXBound;
            }
        }
        else if (LeftRightBool == false){
            xPosition -= speed;
            if (xPosition <= LeftXBound){
                xPosition = LeftXBound;
            }
        }
    }
}
