package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BatchMonitorController {

  private final JobExplorer jobExplorer;

  @GetMapping("/monitor/job")
  public String monitorJob(@RequestParam String jobName) {
    StringBuilder sb = new StringBuilder();

    List<JobInstance> jobInstances = jobExplorer.getJobInstances(jobName, 0, 10);
    if (jobInstances.isEmpty())
      return "No job instances found.";

    for (JobInstance instance : jobInstances) {
      sb.append("📦 JobInstance ID: ").append(instance.getInstanceId())
          .append(", name: ").append(instance.getJobName()).append("\n");

      List<JobExecution> executions = jobExplorer.getJobExecutions(instance);
      for (JobExecution execution : executions) {
        sb.append("  🔄 JobExecution ID: ").append(execution.getId())
            .append(", Status: ").append(execution.getStatus())
            .append(", Start: ").append(execution.getStartTime())
            .append(", End: ").append(execution.getEndTime()).append("\n");

        ExecutionContext jobCtx = execution.getExecutionContext();
        if (!jobCtx.isEmpty()) {
          sb.append("    📄 Job ExecutionContext:\n");
          jobCtx.entrySet()
              .forEach(e -> sb.append("      ").append(e.getKey()).append(" = ").append(e.getValue()).append("\n"));
        }

        for (StepExecution step : execution.getStepExecutions()) {
          sb.append("    🔹 Step: ").append(step.getStepName())
              .append(", Status: ").append(step.getStatus())
              .append(", Read: ").append(step.getReadCount())
              .append(", Write: ").append(step.getWriteCount()).append("\n");

          ExecutionContext stepCtx = step.getExecutionContext();
          if (!stepCtx.isEmpty()) {
            sb.append("      📄 Step ExecutionContext:\n");
            stepCtx.entrySet()
                .forEach(e -> sb.append("        ").append(e.getKey()).append(" = ").append(e.getValue()).append("\n"));
          }
        }
      }
    }

    return sb.toString();
  }
}
