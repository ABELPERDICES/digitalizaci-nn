import java.util.ArrayList;
import java.util.Random;

public class Main {

    public static void main(String[] args) {

        CloudServer cloud = new CloudServer();
        ArrayList<FogNode> fogs = new ArrayList<>();

        // Crear 5 fogs con 5 edges cada uno
        for (int i = 0; i < 5; i++) {
            FogNode fog = new FogNode(cloud, i);
            fogs.add(fog);

            for (int j = 0; j < 5; j++) {
                EdgeNode edge = new EdgeNode(fog, j);
                fog.addEdge(edge);
            }
        }

        boolean stop = false;

        while (!stop) {
            for (FogNode fog : fogs) {
                for (EdgeNode edge : fog.getEdges()) {

                    edge.sendData();

                    if (fog.reachedLimit()) {
                        stop = true;
                        break;
                    }
                }
                if (stop) break;
            }
        }

        System.out.println("\n Se alcanzaron 20 temperaturas altas. Sistema detenido.");
        cloud.showSummary();
    }
}

class SensorData {

    private final String sensorId;
    private final double temperature;

    public SensorData(String sensorId, double temperature) {
        this.sensorId = sensorId;
        this.temperature = temperature;
    }

    public double getTemperature() {
        return temperature;
    }

    @Override
    public String toString() {
        return sensorId + " | Temp: " + temperature;
    }
}

class CloudServer {

    private ArrayList<SensorData> dataList = new ArrayList<>();

    public void saveBatch(ArrayList<SensorData> batch) {

        System.out.println("☁️ Cloud recibe lote de " + batch.size() + " datos");

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        dataList.addAll(batch);
    }

    public void showSummary() {
        System.out.println("\n--- RESUMEN CLOUD ---");

        for (SensorData data : dataList) {
            System.out.println(data);
        }

        System.out.println("Total registros: " + dataList.size());
    }
}

class FogNode {

    private CloudServer cloudServer;
    private int id;
    private int highTempCount = 0;
    private final int LIMIT = 20;

    private ArrayList<EdgeNode> edges = new ArrayList<>();
    private ArrayList<SensorData> buffer = new ArrayList<>();

    public FogNode(CloudServer cloudServer, int id) {
        this.cloudServer = cloudServer;
        this.id = id;
    }

    public void addEdge(EdgeNode edge) {
        edges.add(edge);
    }

    public ArrayList<EdgeNode> getEdges() {
        return edges;
    }

    public void processData(SensorData data) {

        System.out.println("Fog " + id + " recibe: " + data);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (data.getTemperature() > 30) {
            highTempCount++;
            System.out.println("⚠️ Fog " + id + " temperatura ALTA (" + highTempCount + ")");
        }

        buffer.add(data);

        // Enviar de 5 en 5
        if (buffer.size() == 5) {
            cloudServer.saveBatch(new ArrayList<>(buffer));
            buffer.clear();
        }
    }

    public boolean reachedLimit() {
        return highTempCount >= LIMIT;
    }

    public int getId() {
        return id;
    }
}

class EdgeNode {

    private FogNode fogNode;
    private int id;
    private Random random = new Random();

    public EdgeNode(FogNode fogNode, int id) {
        this.fogNode = fogNode;
        this.id = id;
    }

    public void sendData() {

        double temp = 15 + (40 - 15) * random.nextDouble();
        String sensorName = "Fog-" + fogNode.getId() + "-Edge-" + id;

        SensorData data = new SensorData(sensorName, temp);

        System.out.println("Edge " + id + " (Fog " + fogNode.getId() + ") genera: " + data);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        fogNode.processData(data);
    }
}