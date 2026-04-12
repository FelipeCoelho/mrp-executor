package com.oncoprod.mrp.application.mapper;

import com.oncoprod.mrp.application.command.ExecuteMrpCommand;
import com.oncoprod.mrp.application.dto.MrpExecutionRequest;
import com.oncoprod.mrp.domain.vo.ExecutionRestrictions;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class MrpRequestMapper {

    public ExecuteMrpCommand toCommand(MrpExecutionRequest request) {
        var restrictions = new ExecutionRestrictions(
            request.executionRestrictions().suspendOnSaturdays(),
            request.executionRestrictions().suspendOnSundays(),
            request.executionRestrictions().suspendOnNationalHolidays()
        );

        return new ExecuteMrpCommand(
            request.distributionCenters(),
            Optional.ofNullable(request.materialCategory()),
            request.frequency(),
            request.startExecutionDate(),
            Optional.ofNullable(request.endExecutionDate()),
            restrictions
        );
    }
}
