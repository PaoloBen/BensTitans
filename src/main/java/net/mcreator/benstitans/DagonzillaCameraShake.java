package net.mcreator.benstitans;

import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DagonzillaCameraShake {
    
    private static final RandomSource random = RandomSource.create();
    
     
    private static final List<ShakeInstance> activeShakes = new ArrayList<>();

    public static void addShake(float intensity, int ticks, int delay) {
        activeShakes.add(new ShakeInstance(intensity, ticks, delay));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            
             
            Iterator<ShakeInstance> iterator = activeShakes.iterator();
            while (iterator.hasNext()) {
                ShakeInstance shake = iterator.next();
                
                if (shake.delay > 0) {
                    shake.delay--;
                } else if (shake.ticks > 0) {
                    shake.ticks--;
                }
                
                 
                if (shake.ticks <= 0 && shake.delay <= 0) {
                    iterator.remove();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        if (!activeShakes.isEmpty()) {
            float totalYaw = 0.0F;
            float totalPitch = 0.0F;
            float totalRoll = 0.0F;

             
            for (ShakeInstance shake : activeShakes) {
                if (shake.delay <= 0 && shake.ticks > 0) {
                    float fadeOut = (float) shake.ticks / (float) shake.maxTicks; 
                    float magnitude = shake.intensity * fadeOut; 
                    
                    if (magnitude > 0) {
                        totalYaw += (random.nextFloat() - 0.5F) * magnitude * 4.0F;
                        totalPitch += (random.nextFloat() - 0.5F) * magnitude * 4.0F;
                        totalRoll += (random.nextFloat() - 0.5F) * magnitude * 3.0F;
                    }
                }
            }

             
            event.setYaw(event.getYaw() + totalYaw);
            event.setPitch(event.getPitch() + totalPitch);
            event.setRoll(event.getRoll() + totalRoll);
        }
    }

    @SubscribeEvent
    public static void onSoundPlayed(PlaySoundEvent event) {
        if (event.getSound() == null || event.getSound().getLocation() == null) return;
        
        String soundName = event.getSound().getLocation().getPath();
        float intensity = 0.0F;
        int ticks = 0;
        int delay = 0; 
        
         
        double customMaxDistance = 80.0D;
        double customMaxVertical = 15.0D;

         
        if (soundName.equals("dagonzilla_stomp")) {
            intensity = 0.5F; 
            ticks = 10; 
            delay = 0; 
        } else if (soundName.equals("titan_stomp_attack")) {
            intensity = 2.0F; 
            ticks = 20; 
            delay = 16; 
        } else if (soundName.equals("dagonzilla_roar") || soundName.equals("evolved_roar")) {
            intensity = 0.5F; 
            ticks = 55; 
            delay = 0; 
        } else if (soundName.equals("dagonzilla_beam_fire") || soundName.equals("evolved_beam_fire")) {
            intensity = 2.0F; 
            ticks = 10; 
            delay = 0; 
        } else if (soundName.equals("clash_detonation")) {
            intensity = 2.0F; 
            ticks = 20; 
            delay = 0; 
        } else if (soundName.equals("tackle_wound_up")) {
            intensity = 0.5F; 
            ticks = 30; 
            delay = 0; 
        } else if (soundName.equals("nuclear_pulse_fire") || soundName.equals("thermonuclear_pulse_fire")) {
            intensity = 2.0F;   
            ticks = 45;         
            delay = 10;         
            customMaxDistance = 160.0D; 
            customMaxVertical = 60.0D;  
        }

        if (intensity > 0.0F) {
            net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                
                double verticalDistance = Math.abs(player.getY() - event.getSound().getY());
                
                if (verticalDistance < customMaxVertical) {
                    
                    double dx = event.getSound().getX() - player.getX();
                    double dy = event.getSound().getY() - player.getY();
                    double dz = event.getSound().getZ() - player.getZ();
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    
                    if (distance < customMaxDistance) {
                        float falloff = (float) (1.0D - (distance / customMaxDistance));
                        float finalIntensity = intensity * (falloff * falloff);
                        
                         
                        addShake(finalIntensity, ticks, delay);
                    }
                }
            }
        }
    }

     
    private static class ShakeInstance {
        float intensity;
        int ticks;
        int maxTicks;
        int delay;

        ShakeInstance(float intensity, int ticks, int delay) {
            this.intensity = intensity;
            this.ticks = ticks;
            this.maxTicks = ticks;
            this.delay = delay;
        }
    }
}