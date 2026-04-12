package io.github.shinyruo.hellocucumber.web;

import io.github.shinyruo.hellocucumber.web.dto.StepResultDto;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;

import java.util.concurrent.ConcurrentLinkedQueue;

public class ResultCollector implements ConcurrentEventListener {

    private static final ConcurrentLinkedQueue<StepResultDto> events = new ConcurrentLinkedQueue<>();

    public static void reset() {
        events.clear();
    }

    public static ConcurrentLinkedQueue<StepResultDto> getEvents() {
        return events;
    }

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunStarted.class, event -> {});
        publisher.registerHandlerFor(TestCaseStarted.class, this::handleTestCaseStarted);
        publisher.registerHandlerFor(TestStepFinished.class, this::handleTestStepFinished);
        publisher.registerHandlerFor(TestCaseFinished.class, this::handleTestCaseFinished);
        publisher.registerHandlerFor(TestRunFinished.class, event -> {});
    }

    private void handleTestCaseStarted(TestCaseStarted event) {
        TestCase testCase = event.getTestCase();
        String name = testCase.getName();
        int line = testCase.getLocation().getLine();
        events.add(StepResultDto.scenarioStart(name, line));
    }

    private void handleTestStepFinished(TestStepFinished event) {
        TestStep testStep = event.getTestStep();
        Result result = event.getResult();

        String keyword = "";
        String text = "";
        int line = 0;

        if (testStep instanceof PickleStepTestStep pickleStep) {
            Step step = pickleStep.getStep();
            keyword = step.getKeyword();
            text = step.getText();
            line = step.getLocation().getLine();
        } else if (testStep instanceof HookTestStep hookStep) {
            keyword = "Hook";
            text = hookStep.getHookType().toString();
            line = 0;
        }

        String status = result.getStatus().name();
        long duration = result.getDuration() != null ? result.getDuration().toMillis() : 0;

        StepResultDto dto = StepResultDto.step(keyword, text, line, status, duration);
        if (result.getError() != null) {
            dto.setError(result.getError().getMessage());
        }
        events.add(dto);
    }

    private void handleTestCaseFinished(TestCaseFinished event) {
        Result result = event.getResult();
        String name = event.getTestCase().getName();
        String status = result.getStatus().name();
        long duration = result.getDuration() != null ? result.getDuration().toMillis() : 0;
        events.add(StepResultDto.scenarioEnd(name, status, duration));
    }
}
