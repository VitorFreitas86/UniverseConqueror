package com.badlogic.UniverseConqueror.ContactListener;

import com.badlogic.UniverseConqueror.ECS.systems.HealthSystem;
import com.badlogic.UniverseConqueror.ECS.systems.ItemCollectionSystem;
import com.badlogic.ashley.core.Engine;
import com.badlogic.gdx.physics.box2d.*;

public class ContactListenerWrapper implements ContactListener {

    private final MapContactListener myContactListener;
    private final BulletContactListener bulletContactListener;
    private final World world;
    public ContactListenerWrapper(Engine engine, ItemCollectionSystem itemCollectionSystem, HealthSystem healthSystem,World world) {
        this.world = world;
        this.myContactListener = new MapContactListener(engine, itemCollectionSystem, healthSystem);
        this.bulletContactListener = new BulletContactListener(engine,world);

    }

    @Override
    public void beginContact(Contact contact) {
        // Delegate to both listeners
        bulletContactListener.beginContact(contact); // Handles bullet collisions
        myContactListener.beginContact(contact);     // Handles other collisions (player, items, etc.)
    }

    @Override
    public void endContact(Contact contact) {
        myContactListener.endContact(contact);
        bulletContactListener.endContact(contact);
    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {
        myContactListener.preSolve(contact, oldManifold);
        bulletContactListener.preSolve(contact, oldManifold);
    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {
        myContactListener.postSolve(contact, impulse);
        bulletContactListener.postSolve(contact, impulse);
    }
}
