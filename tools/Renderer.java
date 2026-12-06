import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Renderer {

    private static final Vec LIGHT = new Vec(0.45, 0.82, 0.55).normalize();
    private static final double[] FACE_SHADE = {0.62, 1.00, 0.86, 0.94, 0.74, 0.88};
    private static final double DISTANCE = 36.0;

    private Renderer() {
    }

    private static final class Hit {
        double t;
        int face;
        double px;
        double py;
        double pz;
    }

    public static BufferedImage render(ModelDefHolder holder, Map<String, BufferedImage> textureImages,
                                       int size, double yawDegrees, double pitchDegrees, double zoom) {
        Map<String, int[]> rasters = new LinkedHashMap<>();
        for (Map.Entry<String, BufferedImage> entry : textureImages.entrySet()) {
            BufferedImage image = entry.getValue();
            int[] data = new int[image.getWidth() * image.getHeight()];
            image.getRGB(0, 0, image.getWidth(), image.getHeight(), data, 0, image.getWidth());
            rasters.put(entry.getKey(), data);
        }

        int total = size * size;
        int[] pixels = new int[total];
        double[] zbuffer = new double[total];
        Arrays.fill(zbuffer, Double.MAX_VALUE);

        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        double tan = Math.tan(Math.toRadians(17.0)) / zoom;
        Vec camera = Vec.rotateView(new Vec(0, 0, DISTANCE), pitch, yaw);
        // Модели предметов заданы в пространстве 0..16 (центр ~8,8,8),
        // поэтому для превью совмещаем центр модели с началом координат.
        Vec center = modelCenter(holder.model);
        Vec rayOrigin = camera.add(center);

        double[] directions = new double[total * 3];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double ndcX = 2.0 * (x + 0.5) / size - 1.0;
                double ndcY = 1.0 - 2.0 * (y + 0.5) / size;
                Vec dir = Vec.rotateView(new Vec(ndcX * tan, ndcY * tan, -1.0), pitch, yaw).normalize();
                int index = (y * size + x) * 3;
                directions[index] = dir.x();
                directions[index + 1] = dir.y();
                directions[index + 2] = dir.z();
            }
        }

        Hit hit = new Hit();
        for (Model.Element element : holder.model.elements) {
            int[] bounds = screenBounds(element, center, pitch, yaw, tan, size);
            if (bounds == null) {
                continue;
            }

            Vec rotationOrigin = new Vec(element.ox, element.oy, element.oz);
            Vec localCamera = Vec.rotateAxis(rayOrigin.sub(rotationOrigin), element.axis, -element.angle)
                    .add(rotationOrigin);
            double ox = localCamera.x();
            double oy = localCamera.y();
            double oz = localCamera.z();

            double radians = Math.toRadians(element.angle);
            double cos = Math.cos(radians);
            double sin = Math.sin(radians);
            String axis = element.axis == null ? "" : element.axis.toLowerCase();

            double[] shades = new double[6];
            for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
                Vec normal = faceNormal(faceIndex);
                Vec worldNormal = Vec.rotateAxis(normal, element.axis, element.angle).normalize();
                double lambert = Math.max(0.0, worldNormal.dot(LIGHT));
                shades[faceIndex] = Math.min(1.22, (0.48 + 0.72 * lambert) * FACE_SHADE[faceIndex]);
            }

            for (int y = bounds[1]; y <= bounds[3]; y++) {
                int row = y * size;
                for (int x = bounds[0]; x <= bounds[2]; x++) {
                    int pixelIndex = row + x;
                    int directionIndex = pixelIndex * 3;
                    double dx = directions[directionIndex];
                    double dy = directions[directionIndex + 1];
                    double dz = directions[directionIndex + 2];

                    double lx;
                    double ly;
                    double lz;
                    switch (axis) {
                        case "y" -> {
                            lx = dx * cos - dz * sin;
                            ly = dy;
                            lz = dx * sin + dz * cos;
                        }
                        case "x" -> {
                            lx = dx;
                            ly = dy * cos + dz * sin;
                            lz = -dy * sin + dz * cos;
                        }
                        case "z" -> {
                            lx = dx * cos + dy * sin;
                            ly = -dx * sin + dy * cos;
                            lz = dz;
                        }
                        default -> {
                            lx = dx;
                            ly = dy;
                            lz = dz;
                        }
                    }

                    if (!intersect(ox, oy, oz, lx, ly, lz, element, hit)) {
                        continue;
                    }
                    if (hit.t >= zbuffer[pixelIndex]) {
                        continue;
                    }

                    String textureKey = element.textureFor(Model.FACE_NAMES[hit.face]);
                    int[] raster = rasters.get(textureKey);
                    if (raster == null) {
                        raster = rasters.get("core");
                    }
                    if (raster == null) {
                        continue;
                    }

                    double u;
                    double v;
                    switch (hit.face) {
                        case 0, 1 -> {
                            u = (hit.pz - element.z1) / (element.z2 - element.z1);
                            v = 1.0 - (hit.py - element.y1) / (element.y2 - element.y1);
                        }
                        case 4, 5 -> {
                            u = (hit.px - element.x1) / (element.x2 - element.x1);
                            v = 1.0 - (hit.py - element.y1) / (element.y2 - element.y1);
                        }
                        default -> {
                            u = (hit.px - element.x1) / (element.x2 - element.x1);
                            v = (hit.pz - element.z1) / (element.z2 - element.z1);
                        }
                    }
                    double[] uv = element.uvFor(Model.FACE_NAMES[hit.face]);
                    double u1 = uv == null ? 0.0 : uv[0];
                    double v1 = uv == null ? 0.0 : uv[1];
                    double u2 = uv == null ? 16.0 : uv[2];
                    double v2 = uv == null ? 16.0 : uv[3];
                    int textureX = Textures.clamp((int) (u1 + u * (u2 - u1)), 0, 15);
                    int textureY = Textures.clamp((int) (v1 + v * (v2 - v1)), 0, 15);
                    int color = raster[textureY * 16 + textureX];
                    int alpha = (color >>> 24) & 0xFF;
                    if (alpha == 0) {
                        continue;
                    }

                    double shade = shades[hit.face];
                    if ("glow".equals(textureKey)) {
                        shade = Math.max(shade, 1.02);
                    }
                    int red = (int) Math.min(255.0, ((color >> 16) & 0xFF) * shade);
                    int green = (int) Math.min(255.0, ((color >> 8) & 0xFF) * shade);
                    int blue = (int) Math.min(255.0, (color & 0xFF) * shade);
                    pixels[pixelIndex] = 0xFF000000 | (red << 16) | (green << 8) | blue;
                    zbuffer[pixelIndex] = hit.t;
                }
            }
        }

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, size, size, pixels, 0, size);
        return image;
    }

    private static Vec modelCenter(Model.ModelDef model) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (Model.Element element : model.elements) {
            minX = Math.min(minX, element.x1);
            minY = Math.min(minY, element.y1);
            minZ = Math.min(minZ, element.z1);
            maxX = Math.max(maxX, element.x2);
            maxY = Math.max(maxY, element.y2);
            maxZ = Math.max(maxZ, element.z2);
        }
        if (minX > maxX) {
            return new Vec(8, 8, 8);
        }
        return new Vec((minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5);
    }

    private static int[] screenBounds(Model.Element element, Vec center, double pitch, double yaw,
                                      double tan, int size) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? element.x1 : element.x2;
            double y = (corner & 2) == 0 ? element.y1 : element.y2;
            double z = (corner & 4) == 0 ? element.z1 : element.z2;
            Vec world = toWorld(element, new Vec(x, y, z)).sub(center);
            Vec view = Vec.worldToView(world, pitch, yaw);
            double depth = DISTANCE - view.z();
            if (depth <= 0.2) {
                return new int[]{0, 0, size - 1, size - 1};
            }
            double screenX = size * 0.5 + (view.x() / depth) / tan * size * 0.5;
            double screenY = size * 0.5 - (view.y() / depth) / tan * size * 0.5;
            minX = Math.min(minX, screenX);
            minY = Math.min(minY, screenY);
            maxX = Math.max(maxX, screenX);
            maxY = Math.max(maxY, screenY);
        }

        int x1 = Textures.clamp((int) Math.floor(minX) - 2, 0, size - 1);
        int y1 = Textures.clamp((int) Math.floor(minY) - 2, 0, size - 1);
        int x2 = Textures.clamp((int) Math.ceil(maxX) + 2, 0, size - 1);
        int y2 = Textures.clamp((int) Math.ceil(maxY) + 2, 0, size - 1);
        if (x2 < x1 || y2 < y1) {
            return null;
        }
        return new int[]{x1, y1, x2, y2};
    }

    private static Vec toWorld(Model.Element element, Vec local) {
        if (element.axis == null || Math.abs(element.angle) < 1e-9) {
            return local;
        }
        Vec origin = new Vec(element.ox, element.oy, element.oz);
        return Vec.rotateAxis(local.sub(origin), element.axis, element.angle).add(origin);
    }

    private static Vec faceNormal(int face) {
        return switch (face) {
            case 0 -> new Vec(-1, 0, 0);
            case 1 -> new Vec(1, 0, 0);
            case 2 -> new Vec(0, -1, 0);
            case 3 -> new Vec(0, 1, 0);
            case 4 -> new Vec(0, 0, -1);
            default -> new Vec(0, 0, 1);
        };
    }

    private static boolean intersect(double ox, double oy, double oz,
                                     double dx, double dy, double dz,
                                     Model.Element element, Hit out) {
        double tMin = -1.0e30;
        double tMax = 1.0e30;
        int face = -1;

        if (Math.abs(dx) < 1.0e-9) {
            if (ox < element.x1 || ox > element.x2) {
                return false;
            }
        } else {
            double inverse = 1.0 / dx;
            double near;
            double far;
            int nearFace;
            if (dx > 0) {
                near = (element.x1 - ox) * inverse;
                far = (element.x2 - ox) * inverse;
                nearFace = 0;
            } else {
                near = (element.x2 - ox) * inverse;
                far = (element.x1 - ox) * inverse;
                nearFace = 1;
            }
            if (near > tMin) {
                tMin = near;
                face = nearFace;
            }
            if (far < tMax) {
                tMax = far;
            }
            if (tMin > tMax) {
                return false;
            }
        }

        if (Math.abs(dy) < 1.0e-9) {
            if (oy < element.y1 || oy > element.y2) {
                return false;
            }
        } else {
            double inverse = 1.0 / dy;
            double near;
            double far;
            int nearFace;
            if (dy > 0) {
                near = (element.y1 - oy) * inverse;
                far = (element.y2 - oy) * inverse;
                nearFace = 2;
            } else {
                near = (element.y2 - oy) * inverse;
                far = (element.y1 - oy) * inverse;
                nearFace = 3;
            }
            if (near > tMin) {
                tMin = near;
                face = nearFace;
            }
            if (far < tMax) {
                tMax = far;
            }
            if (tMin > tMax) {
                return false;
            }
        }

        if (Math.abs(dz) < 1.0e-9) {
            if (oz < element.z1 || oz > element.z2) {
                return false;
            }
        } else {
            double inverse = 1.0 / dz;
            double near;
            double far;
            int nearFace;
            if (dz > 0) {
                near = (element.z1 - oz) * inverse;
                far = (element.z2 - oz) * inverse;
                nearFace = 4;
            } else {
                near = (element.z2 - oz) * inverse;
                far = (element.z1 - oz) * inverse;
                nearFace = 5;
            }
            if (near > tMin) {
                tMin = near;
                face = nearFace;
            }
            if (far < tMax) {
                tMax = far;
            }
            if (tMin > tMax) {
                return false;
            }
        }

        if (tMax < Math.max(tMin, 0.0)) {
            return false;
        }
        double t = tMin > 1.0e-6 ? tMin : tMax;
        if (t <= 1.0e-6) {
            return false;
        }
        out.t = t;
        out.face = face < 0 ? 5 : face;
        out.px = ox + dx * t;
        out.py = oy + dy * t;
        out.pz = oz + dz * t;
        return true;
    }

    public static final class ModelDefHolder {
        public final Model.ModelDef model;

        public ModelDefHolder(Model.ModelDef model) {
            this.model = model;
        }
    }
}
