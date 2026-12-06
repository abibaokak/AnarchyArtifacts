public record Vec(double x, double y, double z) {

    public Vec add(Vec other) {
        return new Vec(x + other.x, y + other.y, z + other.z);
    }

    public Vec sub(Vec other) {
        return new Vec(x - other.x, y - other.y, z - other.z);
    }

    public Vec mul(double factor) {
        return new Vec(x * factor, y * factor, z * factor);
    }

    public double dot(Vec other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public Vec normalize() {
        double length = length();
        if (length < 1e-9) {
            return new Vec(0, 0, 0);
        }
        return new Vec(x / length, y / length, z / length);
    }

    public static Vec rotX(Vec v, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec(v.x, v.y * cos - v.z * sin, v.y * sin + v.z * cos);
    }

    public static Vec rotY(Vec v, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec(v.x * cos + v.z * sin, v.y, -v.x * sin + v.z * cos);
    }

    public static Vec rotZ(Vec v, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec(v.x * cos - v.y * sin, v.x * sin + v.y * cos, v.z);
    }

    public static Vec rotateAxis(Vec v, String axis, double degrees) {
        if (axis == null || Math.abs(degrees) < 1e-9) {
            return v;
        }
        double radians = Math.toRadians(degrees);
        return switch (axis.toLowerCase()) {
            case "x" -> rotX(v, radians);
            case "y" -> rotY(v, radians);
            case "z" -> rotZ(v, radians);
            default -> v;
        };
    }

    public static Vec rotateView(Vec v, double pitch, double yaw) {
        return rotY(rotX(v, pitch), yaw);
    }

    public static Vec worldToView(Vec v, double pitch, double yaw) {
        return rotX(rotY(v, -yaw), -pitch);
    }
}
