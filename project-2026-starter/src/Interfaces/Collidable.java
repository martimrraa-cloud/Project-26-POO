package Interfaces;

import objects.SimpleObject;

// define o que acontece ao um objeto quando entra em contacto
public interface Collidable {
    public void onCollision(SimpleObject object);
}
