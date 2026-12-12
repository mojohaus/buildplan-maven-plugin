/*
 * Copyright MojoHaus and Contributors
 * Based on work Copyright (C) 2012 Jean-Christophe Gay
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
package org.codehaus.mojo.buildplan;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.model.Model;
import org.apache.maven.plugin.logging.SystemStreamLog;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class OutputFileTest {

    @TempDir
    Path tempDir;

    @Test
    void output_file_gets_the_plan_without_ansi_codes() throws Exception {
        File outputFile = tempDir.resolve("list.txt").toFile();
        List<String> infos = new ArrayList<>();
        ListMojo mojo = mojo("list-outputfile-and-color", outputFile, infos);

        // the colour codes the console renderer puts around a plugin's prefix
        mojo.handleOutput(
                "\nmaven-\u001b[32mresources\u001b[m-plugin | 2.6\nmaven-\u001b[1;32mjar\u001b[m-plugin | 2.4");

        assertThat(Files.readAllLines(outputFile.toPath(), Charset.defaultCharset()))
                .containsExactly(
                        "",
                        "Build Plan for list-outputfile-and-color: ",
                        "maven-resources-plugin | 2.6",
                        "maven-jar-plugin | 2.4");
        assertThat(infos).containsExactly("Wrote build plan output to: " + outputFile);
    }

    private static ListMojo mojo(String projectName, File outputFile, List<String> infos) throws Exception {
        Model model = new Model();
        model.setName(projectName);
        ListMojo mojo = new ListMojo(null, null);
        mojo.setLog(new SystemStreamLog() {
            @Override
            public void info(CharSequence content) {
                infos.add(content.toString());
            }
        });
        set(mojo, "project", new MavenProject(model));
        set(mojo, "outputFile", outputFile);
        return mojo;
    }

    private static void set(AbstractLifecycleMojo mojo, String name, Object value) throws Exception {
        Field field = AbstractLifecycleMojo.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(mojo, value);
    }
}
