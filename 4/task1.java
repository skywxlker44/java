import java.util.Locale;

class Vector3D {
    private final double startX;
    private final double startY;
    private final double startZ;
    private final double endX;
    private final double endY;
    private final double endZ;

    Vector3D(double startX, double startY, double startZ,
             double endX, double endY, double endZ) {
        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        this.endX = endX;
        this.endY = endY;
        this.endZ = endZ;
    }

    double getDx() {
        return endX - startX;
    }

    double getDy() {
        return endY - startY;
    }

    double getDz() {
        return endZ - startZ;
    }

    Vector3D add(Vector3D other) {
        double sumDx = this.getDx() + other.getDx();
        double sumDy = this.getDy() + other.getDy();
        double sumDz = this.getDz() + other.getDz();
        return new Vector3D(
                this.startX,
                this.startY,
                this.startZ,
                this.startX + sumDx,
                this.startY + sumDy,
                this.startZ + sumDz
        );
    }

    double dotProduct(Vector3D other) {
        return this.getDx() * other.getDx()
                + this.getDy() * other.getDy()
                + this.getDz() * other.getDz();
    }

    Vector3D multiply(double scalar) {
        return new Vector3D(
                this.startX,
                this.startY,
                this.startZ,
                this.startX + this.getDx() * scalar,
                this.startY + this.getDy() * scalar,
                this.startZ + this.getDz() * scalar
        );
    }

    double length() {
        double dx = getDx();
        double dy = getDy();
        double dz = getDz();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "start=(%.2f, %.2f, %.2f), end=(%.2f, %.2f, %.2f), delta=(%.2f, %.2f, %.2f)",
                startX, startY, startZ, endX, endY, endZ, getDx(), getDy(), getDz());
    }
}

public class Vector3DApp {
    public static void main(String[] args) {
        Vector3D v1 = new Vector3D(1, 2, 3, 3, 3, 7);
        Vector3D v2 = new Vector3D(0, 0, 0, 3, 2, 1);
        Vector3D v3 = new Vector3D(-1, 4, 2, 2, 1, 5);

        System.out.println("v1: " + v1);
        System.out.println("v2: " + v2);
        System.out.println("v3: " + v3);
        System.out.println("v1 + v2: " + v1.add(v2));
        System.out.println("v1 · v2: " + v1.dotProduct(v2));
        System.out.println("v2 * 2.5: " + v2.multiply(2.5));
        System.out.println("|v1|: " + v1.length());
        System.out.println("|v3|: " + v3.length());
    }
}