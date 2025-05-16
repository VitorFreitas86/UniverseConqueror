package com.badlogic.UniverseConqueror.ECS.entity;

import com.badlogic.UniverseConqueror.ECS.components.*;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.PooledEngine;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.Gdx;

import javax.swing.*;

public class BulletFactory {
    private static Texture bulletTexture;

    static {
        bulletTexture = new Texture("bullet.png");  // Carrega a textura da bala
         }

    public Entity createBullet(PooledEngine engine, World world, float x, float y, Vector2 target) {
        // Cria a entidade da bala
        Entity entity = engine.createEntity();
        System.out.println("Creating entity for the bullet: " + entity);
        System.out.println("Creating bullet at position: " + x + ", " + y);  // Log para verificar a criação da bala

        // Cria e adiciona o componente de posição
        PositionComponent position = engine.createComponent(PositionComponent.class);
        position.position.set(x, y);
        entity.add(position);

        BulletComponent bulletComponent = engine.createComponent(BulletComponent.class);
        entity.add(bulletComponent);
        // Cria e adiciona o componente de velocidade

        VelocityComponent velocity = engine.createComponent(VelocityComponent.class);
        Vector2 direction = target.cpy().sub(x, y).nor();  // Calcula a direção
        velocity.velocity = direction.scl(bulletComponent.speed);  // Aplica a velocidade
        entity.add(velocity);



        TransformComponent transformComponent = engine.createComponent(TransformComponent.class);
        transformComponent.position.set(x, y, 0);  // Definindo a posição
        entity.add(transformComponent);
        // Cria e adiciona o componente de física (Box2D)
        PhysicsComponent physics = engine.createComponent(PhysicsComponent.class);
        physics.body = createBody(world, x, y,entity);
        entity.add(physics);
        System.out.println("Bullet direction: " + direction);
        TextureComponent textureComponent = engine.createComponent(TextureComponent.class);
        textureComponent.texture = bulletTexture;  // Atribui a textura da bala
        entity.add(textureComponent);
        // Adiciona a entidade da bala à engine
        engine.addEntity(entity);

        return entity;
    }

    private Body createBody(World world, float x, float y, Entity bulletEntity) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x, y);
        Body body = world.createBody(bodyDef);

        // Cria o shape para a bala
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(80f, 10f);  // metade do tamanho

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 0.1f;
        fixtureDef.restitution = 0.5f;  // Leve impulso
        fixtureDef.friction = 0.1f;

        // Define o fixture da bala e atribui um userData para facilitar a identificação
        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("bullet");  // Identifica o fixture como "bullet"
        body.setUserData(bulletEntity);
        shape.dispose();  // Descarte do shape após o fixture ser criado
        body.setFixedRotation(false);
        return body;
    }

    public static void dispose() {
        if (bulletTexture != null) {
            bulletTexture.dispose();  // Descarte da textura quando não for mais necessária
        }
    }
}

