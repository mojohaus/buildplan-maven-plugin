/*
 * Copyright (C) 2012 Jean-Christophe Gay (contact@jeanchristophegay.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.codehaus.mojo.buildplan.display;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import org.apache.maven.lifecycle.DefaultLifecycles;
import org.apache.maven.lifecycle.Lifecycle;
import org.apache.maven.plugin.MojoExecution;

public abstract class AbstractTableDescriptor implements TableDescriptor {

    protected static Map<TableColumn, Integer> findMaxSize(
            Collection<MojoExecution> executions, DefaultLifecycles defaultLifecycles, TableColumn... columns) {

        Map<TableColumn, Integer> result = new EnumMap<>(TableColumn.class);

        for (TableColumn column : TableColumn.values()) {
            result.put(column, column.title().length());
        }
        executions.stream()
                .map(e -> new MojoExecutionDisplay(e, defaultLifecycles))
                .forEach(execution -> {
                    for (TableColumn column : columns) {
                        switch (column) {
                            case ARTIFACT_ID:
                                result.merge(column, safeLength(execution.getArtifactId()), Math::max);
                                break;
                            case EXECUTION_ID:
                                result.merge(column, safeLength(execution.getExecutionId()), Math::max);
                                break;
                            case GOAL:
                                result.merge(column, safeLength(execution.getGoal()), Math::max);
                                break;
                            case PHASE:
                                result.merge(column, safeLength(execution.getPhase()), Math::max);
                                break;
                            case LIFECYCLE:
                                Lifecycle lifecycle = defaultLifecycles.get(execution.getPhase());
                                result.merge(column, lifecycle == null ? 0 : safeLength(lifecycle.getId()), Math::max);
                                break;
                            case VERSION:
                                result.merge(column, safeLength(execution.getVersion()), Math::max);
                                break;
                        }
                    }
                });
        return result;
    }

    private static int safeLength(String string) {
        return Objects.toString(string, "").length();
    }
}
