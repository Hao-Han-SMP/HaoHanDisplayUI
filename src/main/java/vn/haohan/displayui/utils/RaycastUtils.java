/*
 * Copyright (C) 2026 HaoHanSMP
 *
 * This file is part of HaoHanDisplayUI.
 *
 * HaoHanDisplayUI is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * HaoHanDisplayUI is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with HaoHanDisplayUI. If not, see <https://www.gnu.org/licenses/>.
 */
package vn.haohan.displayui.utils;

import org.bukkit.util.Vector;

public final class RaycastUtils {
    private RaycastUtils() {}

    public static Projection project(Vector eye, Vector rayDirection, Vector planeOrigin,
                              Vector planeNormal, float pixelsPerBlock,
                              double maxDistance) {
        double nx = planeNormal.getX();
        double nz = planeNormal.getZ();
        double lenSq = nx * nx + nz * nz;
        if (lenSq < 0.0001) return null;
        double invLen = 1.0 / Math.sqrt(lenSq);
        nx *= invLen;
        nz *= invLen;
        return projectNormalized(eye, rayDirection, planeOrigin,
                nx, 0.0, nz,
                nz, 0.0, -nx,
                0.0, 1.0, 0.0,
                pixelsPerBlock, maxDistance);
    }

    public static Projection project(Vector eye, Vector rayDirection, Vector planeOrigin,
                              Vector planeNormal, Vector planeRight, Vector planeUp,
                              float pixelsPerBlock, double maxDistance) {
        double nLenSq = planeNormal.lengthSquared();
        double rLenSq = planeRight.lengthSquared();
        double uLenSq = planeUp.lengthSquared();
        if (nLenSq < 0.0001 || rLenSq < 0.0001 || uLenSq < 0.0001) return null;

        double invN = 1.0 / Math.sqrt(nLenSq);
        double invR = 1.0 / Math.sqrt(rLenSq);
        double invU = 1.0 / Math.sqrt(uLenSq);
        return projectNormalized(eye, rayDirection, planeOrigin,
                planeNormal.getX() * invN, planeNormal.getY() * invN, planeNormal.getZ() * invN,
                planeRight.getX() * invR, planeRight.getY() * invR, planeRight.getZ() * invR,
                planeUp.getX() * invU, planeUp.getY() * invU, planeUp.getZ() * invU,
                pixelsPerBlock, maxDistance);
    }

    private static Projection projectNormalized(Vector eye, Vector rayDirection, Vector planeOrigin,
                                                double nx, double ny, double nz,
                                                double rx, double ry, double rz,
                                                double ux, double uy, double uz,
                                                float pixelsPerBlock, double maxDistance) {
        double rayLenSq = rayDirection.lengthSquared();
        if (rayLenSq == 0.0) return null;
        double invRay = 1.0 / Math.sqrt(rayLenSq);
        double dx = rayDirection.getX() * invRay;
        double dy = rayDirection.getY() * invRay;
        double dz = rayDirection.getZ() * invRay;

        double denominator = nx * dx + ny * dy + nz * dz;
        if (Math.abs(denominator) < 1.0e-6) return null;

        double ex = eye.getX();
        double ey = eye.getY();
        double ez = eye.getZ();
        double px = planeOrigin.getX();
        double py = planeOrigin.getY();
        double pz = planeOrigin.getZ();

        double distance = (nx * (px - ex) + ny * (py - ey) + nz * (pz - ez)) / denominator;
        if (distance <= 0.0 || distance > maxDistance) return null;

        double ox = ex + dx * distance - px;
        double oy = ey + dy * distance - py;
        double oz = ez + dz * distance - pz;

        float localX = (float) ((ox * rx + oy * ry + oz * rz) * pixelsPerBlock);
        float localY = (float) (-(ox * ux + oy * uy + oz * uz) * pixelsPerBlock);
        return new Projection(localX, localY, distance);
    }

    public record Projection(float localX, float localY, double distance) {}
}
