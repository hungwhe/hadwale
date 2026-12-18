/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.MeteorClient
 *  meteordevelopment.meteorclient.systems.modules.Category
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.orbit.listeners.IListener
 */
package com.pptaddon.addon.modules;

import com.pptaddon.addon.modules.PPTHandler;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.listeners.IListener;

public abstract class PPTModule
extends Module {
    private final List<IListener> managedListeners = new ArrayList<IListener>();

    public PPTModule(Category category, String name, String description) {
        super(category, name, description);
    }

    public void onActivate() {
        this.subscribeHandlers();
    }

    public void onDeactivate() {
        this.unsubscribeHandlers();
    }

    private void subscribeHandlers() {
        this.unsubscribeHandlers();
        for (Class<?> klass = ((Object)((Object)this)).getClass(); klass != null && klass != PPTModule.class && klass != Module.class; klass = klass.getSuperclass()) {
            for (Method method : klass.getDeclaredMethods()) {
                MethodHandle handler;
                if (!method.isAnnotationPresent(PPTHandler.class) || method.getParameterCount() != 1 || method.getReturnType() != Void.TYPE) continue;
                final Class<?> eventType = method.getParameterTypes()[0];
                final int priority = method.getAnnotation(PPTHandler.class).priority();
                try {
                    handler = MethodHandles.privateLookupIn(klass, MethodHandles.lookup()).unreflect(method).bindTo((Object)this).asType(MethodType.methodType(Void.TYPE, Object.class));
                }
                catch (IllegalAccessException exception) {
                    throw new IllegalStateException("Unable to bind PPT event handler " + String.valueOf(method), exception);
                }
                IListener listener = new IListener(){

                    public void call(Object event) {
                        try {
                            handler.invokeExact(event);
                        }
                        catch (Throwable throwable) {
                            if (throwable instanceof Error) {
                                Error error = (Error)throwable;
                                throw error;
                            }
                            throwable.printStackTrace();
                        }
                    }

                    public Class<?> getTarget() {
                        return eventType;
                    }

                    public int getPriority() {
                        return priority;
                    }

                    public boolean isStatic() {
                        return false;
                    }
                };
                this.managedListeners.add(listener);
                MeteorClient.EVENT_BUS.subscribe(listener);
            }
        }
    }

    private void unsubscribeHandlers() {
        for (IListener listener : this.managedListeners) {
            MeteorClient.EVENT_BUS.unsubscribe(listener);
        }
        this.managedListeners.clear();
    }
}

