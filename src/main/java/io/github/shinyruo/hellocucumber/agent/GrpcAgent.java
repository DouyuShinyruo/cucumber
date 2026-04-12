package io.github.shinyruo.hellocucumber.agent;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.log4j.Log4j2;

import java.util.Properties;
import java.util.concurrent.TimeUnit;

@Log4j2
public class GrpcAgent extends AbstractAgent {

    private final String host;
    private final int port;
    private ManagedChannel channel;

    public GrpcAgent(String agentName, Properties properties) {
        super(agentName, properties);
        this.host = properties.getProperty("host", "localhost");
        this.port = Integer.parseInt(properties.getProperty("port", "9090"));
    }

    /**
     * Connects to a gRPC server using ManagedChannel.
     *
     * @param host the server host
     * @param port the server port
     */
    public void connect(String host, int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        log.info("gRPC Agent {} connected to {}:{}", getAgentName(), host, port);
    }

    /**
     * Connects to the configured host and port from properties.
     */
    public void connect() {
        connect(this.host, this.port);
    }

    /**
     * Disconnects from the gRPC server with graceful shutdown.
     */
    public void disconnect() {
        if (channel != null) {
            try {
                channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
                log.info("gRPC Agent {} disconnected from server", getAgentName());
            } catch (InterruptedException e) {
                log.error("Error during disconnect for agent: {}", getAgentName(), e);
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Returns the ManagedChannel for users to create their own stubs.
     * This provides flexibility for users to work with proto-generated stubs.
     *
     * @return the ManagedChannel
     */
    public ManagedChannel getChannel() {
        if (channel == null) {
            throw new IllegalStateException("Channel is not connected. Call connect() first.");
        }
        return channel;
    }

    /**
     * Factory method to create a blocking stub from a given stub class.
     * This allows users to easily create stubs from proto-generated classes.
     *
     * @param stubClass the stub class (e.g., MyServiceGrpc.MyServiceBlockingStub.class)
     * @param <T>       the type of the stub
     * @return the blocking stub instance
     */
    @SuppressWarnings("unchecked")
    public <T> T newBlockingStub(Class<?> stubClass) {
        if (channel == null) {
            throw new IllegalStateException("Channel is not connected. Call connect() first.");
        }
        try {
            // Use reflection to call the static newBlockingStub method
            return (T) stubClass.getMethod("newBlockingStub", ManagedChannel.class).invoke(null, channel);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create blocking stub for " + stubClass.getName(), e);
        }
    }

    /**
     * Checks if the channel is active and ready.
     *
     * @return true if the channel is active and ready, false otherwise
     */
    public boolean isActive() {
        return channel != null && !channel.isShutdown();
    }

    @Override
    public void cleanup() {
        disconnect();
    }
}
