/*
 * Copyright (c) 2026, WSO2 LLC. (http://www.wso2.com).
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package io.ballerina.openapi.generators.openapi;

import io.ballerina.openapi.cmd.OASContractGenerator;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static io.ballerina.openapi.generators.openapi.TestUtils.deleteDirectory;

/**
 * Tests for generating OpenAPI contracts from services in packages of a workspace project.
 */
public class WorkspaceProjectTests {
    private static final Path WORKSPACE_DIR =
            Paths.get("src/test/resources/ballerina-to-openapi/workspace").toAbsolutePath();
    private Path tempDir;

    @BeforeMethod
    public void setup() throws IOException {
        tempDir = Files.createTempDirectory("bal-to-openapi-workspace-test-out-" + System.nanoTime());
    }

    @Test(description = "Generate for a service in a package that is not the first package of the workspace and " +
            "that has a file with the same name as a file in the first package")
    public void testServiceInNonFirstWorkspacePackage() throws IOException {
        String yaml = generate(WORKSPACE_DIR.resolve("svc2/service.bal"), "second_openapi.yaml");
        Assert.assertTrue(yaml.contains("/orders:"), yaml);
        Assert.assertTrue(yaml.contains("Order:"), yaml);
        Assert.assertFalse(yaml.contains("/greeting:"), yaml);
    }

    @Test(description = "Generate for a service in the first package of the workspace")
    public void testServiceInFirstWorkspacePackage() throws IOException {
        String yaml = generate(WORKSPACE_DIR.resolve("svc/service.bal"), "first_openapi.yaml");
        Assert.assertTrue(yaml.contains("/greeting:"), yaml);
    }

    private String generate(Path ballerinaFilePath, String expectedFileName) throws IOException {
        OASContractGenerator generator = new OASContractGenerator();
        generator.generateOAS3DefinitionsAllService(ballerinaFilePath, tempDir, null, false);
        Assert.assertTrue(generator.getDiagnostics().isEmpty(), generator.getDiagnostics().toString());
        Path generated = tempDir.resolve(expectedFileName);
        Assert.assertTrue(Files.exists(generated), "Expected " + expectedFileName + " to be generated");
        return Files.readString(generated);
    }

    @AfterMethod
    public void cleanUp() {
        deleteDirectory(tempDir);
    }
}
