package de.fhdw.robocode;

import robocode.AdvancedRobot;
import robocode.HitByBulletEvent;
import robocode.ScannedRobotEvent;
import robocode.HitWallEvent;
import robocode.RobotDeathEvent;
import robocode.HitRobotEvent;
import java.awt.Color;

public class Torben extends AdvancedRobot {

    private int moveDirection = 1; // 1 = vorwärts, -1 = rückwärts
    private double enemyDistance = 200; // Standard-Distanz zum Gegner

    @Override
    public void run() {
        setColors(Color.black, Color.red, Color.black, Color.red, Color.red);

        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);

        while (true) {
            setTurnRadarRight(360);

            performMovement();

            manageEnergy();

            execute();
        }
    }

    private void performMovement() {

        if (Math.random() > 0.5) {
            setAhead(100 * moveDirection);
        } else {
            setBack(100 * moveDirection);
        }

        if (Math.random() > 0.7) {
            moveDirection *= -1;
        }

        setTurnRight(Math.random() * 60 - 30);
    }

    public void onScannedRobot(ScannedRobotEvent e) {
        enemyDistance = e.getDistance();
        double absoluteBearing = getHeading() + e.getBearing();

        double radarTurn = absoluteBearing - getRadarHeading();
        setTurnRadarRight(normalizeBearing(radarTurn));

        double gunTurn = absoluteBearing - getGunHeading();
        setTurnGunRight(normalizeBearing(gunTurn));

        fireStrategy(e);

        movementStrategy(e);
    }

    private void fireStrategy(ScannedRobotEvent e) {
        double firePower;

        if (enemyDistance < 100) {
            firePower = 3.0; // Maximale Feuerkraft bei Nahkampf
        } else if (enemyDistance < 300) {
            firePower = 2.0;
        } else {
            firePower = 1.0; // Minimale Feuerkraft bei großer Distanz
        }

        // Energie-Check
        if (getEnergy() > firePower) {
            setFire(firePower);
        }
    }

    private void movementStrategy(ScannedRobotEvent e) {
        if (enemyDistance < 150) {
            setAhead(100 * moveDirection);
            setTurnRight(e.getBearing() + 90);
        } else if (enemyDistance > 400) {
            setAhead(100 * moveDirection);
            setTurnRight(e.getBearing());
        } else {
            if (Math.random() > 0.5) {
                setTurnRight(e.getBearing() + 90);
            } else {
                setTurnRight(e.getBearing() - 90);
            }
        }
    }

    public void onHitByBullet(HitByBulletEvent e) {
        moveDirection *= -1; // Richtungswechsel
        setAhead(100 * moveDirection);
        setTurnRight(normalizeBearing(e.getBearing() + 90));
    }

    public void onHitWall(HitWallEvent e) {
        moveDirection *= -1;
        setAhead(100 * moveDirection);
        setTurnRight(90);
    }

    public void onHitRobot(HitRobotEvent e) {
        if (e.isMyFault()) {
            moveDirection *= -1;
            setBack(100);
            setTurnRight(e.getBearing() + 90);

            // Bei Nahkampf stark feuern
            if (e.getBearing() < 10) {
                setFire(3.0);
            }
        }
    }

    public void onRobotDeath(RobotDeathEvent e) {
        setTurnRadarRight(360);
    }

    private void manageEnergy() {
        if (getEnergy() < 20) {
            setAhead(50 * moveDirection);
            setTurnRight(45);
        }
    }

    private double normalizeBearing(double angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
    }
}