package com.horizon.ecotrack.platform.goals.application;

import com.horizon.ecotrack.platform.goals.domain.model.GoalProgress;
import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;

/** A goal together with its progress; progress is null when there is no calculated footprint yet. */
public record GoalWithProgress(ReductionGoal goal, GoalProgress progress) {}
