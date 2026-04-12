package io.github.shinyruo.hellocucumber.agent;

import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;

import java.util.Objects;
import java.util.Properties;

import static java.util.concurrent.TimeUnit.MINUTES;
import static java.util.concurrent.TimeUnit.SECONDS;

@Getter
@Log4j2
public class KubernetesAgent extends AbstractAgent {

    private final KubernetesClient client;

    public KubernetesAgent(String agentName, Properties properties) {
        super(agentName, properties);
        String kubeconfig = properties.getProperty("kubeconfig", null);
        if (kubeconfig != null && !kubeconfig.isBlank()) {
            System.setProperty("kubeconfig", kubeconfig);
        }
        this.client = new KubernetesClientBuilder().build();
    }

    public void createNamespace(String namespace) {
        log.info("Creating namespace: {}", namespace);
        try {
            client.resource(new NamespaceBuilder()
                    .withNewMetadata()
                    .withName(namespace)
                    .endMetadata()
                    .build()).create();

            client.namespaces().withName(namespace).waitUntilCondition(
                    ns -> ns != null && ns.getMetadata().getName().equals(namespace),
                    5, MINUTES
            );

            log.info("Namespace created: {}", namespace);
        } catch (Exception e) {
            log.error("Failed to create namespace: {}", namespace, e);
        }
    }

    public void deleteNamespace(String namespace) {
        log.info("Deleting namespace: {}", namespace);
        try {
            client.namespaces().withName(namespace).delete();
            client.namespaces().withName(namespace).waitUntilCondition(
                    Objects::isNull,
                    5, MINUTES
            );
            log.info("Namespace deleted: {}", namespace);
        } catch (Exception e) {
            log.error("Failed to delete namespace: {}", namespace, e);
        }
    }

    public boolean namespaceExists(String namespace) {
        return client.namespaces().withName(namespace).get() != null;
    }

    public String getNamespaceStatus(String namespace) {
        Namespace ns = client.namespaces().withName(namespace).get();
        return ns != null ? ns.getStatus().getPhase() : null;
    }

    public void createPod(String namespace, String podName, String image) {
        log.info("Creating pod {} in namespace {} from image {}", podName, namespace, image);
        Pod pod = new PodBuilder()
                .withNewMetadata()
                .withName(podName)
                .withNamespace(namespace)
                .endMetadata()
                .withNewSpec()
                .addNewContainer()
                .withName(podName)
                .withImage(image)
                .endContainer()
                .withRestartPolicy("Never")
                .endSpec()
                .build();
        client.pods().inNamespace(namespace).resource(pod).create();
        log.info("Pod {} created in namespace {}", podName, namespace);
    }

    public boolean podReady(String namespace, String podName, long timeoutSeconds) {
        try {
            client.pods().inNamespace(namespace).withName(podName)
                    .waitUntilCondition(pod -> {
                        if (pod == null) return false;
                        return pod.getStatus() != null
                                && "Running".equals(pod.getStatus().getPhase());
                    }, timeoutSeconds, SECONDS);
            Pod pod = client.pods().inNamespace(namespace).withName(podName).get();
            return pod != null && "Running".equals(pod.getStatus().getPhase());
        } catch (Exception e) {
            log.error("Failed to wait for pod {} in namespace {}", podName, namespace, e);
            return false;
        }
    }

    public String getPodStatus(String namespace, String podName) {
        Pod pod = client.pods().inNamespace(namespace).withName(podName).get();
        return pod != null ? pod.getStatus().getPhase() : null;
    }

    public String getPodLogs(String namespace, String podName) {
        return client.pods().inNamespace(namespace).withName(podName).getLog();
    }

    public void deletePod(String namespace, String podName) {
        log.info("Deleting pod {} in namespace {}", podName, namespace);
        client.pods().inNamespace(namespace).withName(podName).delete();
    }

    @Override
    public void cleanup() {
        try {
            if (client != null) {
                client.close();
                log.info("Kubernetes client closed for agent: {}", getAgentName());
            }
        } catch (Exception e) {
            log.error("Error closing Kubernetes client for agent: {}", getAgentName(), e);
        }
    }
}
