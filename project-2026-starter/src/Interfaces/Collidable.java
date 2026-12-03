package Interfaces;

import objects.SimpleObject;

// interface em objetos que contenham consequencias
public interface Collidable {
    public void onCollision(SimpleObject object);
}
