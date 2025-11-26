/*
 * Copyright 1999-2024 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.nacos.console.controller.v3.core;

import com.alibaba.nacos.api.annotation.NacosApi;
import com.alibaba.nacos.console.riskprediction.CrossClusterConfigRiskService;
import com.alibaba.nacos.console.security.Commons;
import com.alibaba.nacos.console.security.action.ActionTypes;
import com.alibaba.nacos.console.security.sign.ApiType;
import com.alibaba.nacos.console.security.sign.SignType;
import com.alibaba.nacos.plugin.auth.annotation.Secured;
import com.alibaba.nacos.common.http.param.MediaType;
import com.alibaba.nacos.api.model.v2.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Cross-cluster configuration risk prediction controller.
 *
 * @author AI Assistant
 * @since 2.3.0
 */
@NacosApi
@RestController
@RequestMapping("/v3/console/core/cross-cluster-config-risk")
public class CrossClusterConfigRiskController {

    @Autowired
    private CrossClusterConfigRiskService crossClusterConfigRiskService;
    
    /**
     * Get risk prediction results for a specific configuration.
     * @param configKey The unique key of the configuration (dataId+group+namespace)
     * @return Risk prediction results
     */
    @GetMapping(value = "/prediction", produces = MediaType.APPLICATION_JSON)
    @Secured(resource = Commons.NACOS_CORE_CONTEXT + "/cross-cluster-config-risk", action = ActionTypes.READ,
            signType = SignType.CONSOLE, apiType = ApiType.CONSOLE_API)
    public Result<CrossClusterConfigRiskService.RiskPredictionResult> getRiskPredictionResult(
            @RequestParam String configKey) {
        return Result.success(crossClusterConfigRiskService.getRiskPredictionResults().get(configKey));
    }
    
    /**
     * Get all risk prediction results.
     * @return All risk prediction results
     */
    @GetMapping(value = "/prediction/all", produces = MediaType.APPLICATION_JSON)
    @Secured(resource = Commons.NACOS_CORE_CONTEXT + "/cross-cluster-config-risk", action = ActionTypes.READ,
            signType = SignType.CONSOLE, apiType = ApiType.CONSOLE_API)
    public Result<Map<String, CrossClusterConfigRiskService.RiskPredictionResult>> getAllRiskPredictionResults() {
        return Result.success(crossClusterConfigRiskService.getRiskPredictionResults());
    }
    
    /**
     * Track configuration changes across clusters.
     * @param configKey The unique key of the configuration (dataId+group+namespace)
     * @param changeTime The time when the configuration was changed
     * @return Success message
     */
    @PostMapping(value = "/track", produces = MediaType.APPLICATION_JSON)
    @Secured(resource = Commons.NACOS_CORE_CONTEXT + "/cross-cluster-config-risk", action = ActionTypes.WRITE,
            signType = SignType.CONSOLE, apiType = ApiType.CONSOLE_API)
    public Result<Void> trackConfigChange(@RequestParam String configKey, @RequestParam long changeTime) {
        crossClusterConfigRiskService.trackConfigChange(configKey, changeTime);
        return Result.success();
    }
    
    /**
     * Detect configuration dependency chain deadlocks.
     * @return Deadlock detection results
     */
    @GetMapping(value = "/deadlocks", produces = MediaType.APPLICATION_JSON)
    @Secured(resource = Commons.NACOS_CORE_CONTEXT + "/cross-cluster-config-risk", action = ActionTypes.READ,
            signType = SignType.CONSOLE, apiType = ApiType.CONSOLE_API)
    public Result<Map<String, CrossClusterConfigRiskService.DeadlockInfo>> detectDeadlocks() {
        return Result.success(crossClusterConfigRiskService.detectDeadlocks());
    }
    
    /**
     * Verify deadlock resolution path.
     * @param deadlockKey The unique key of the deadlock
     * @param resolutionPath The resolution path to verify
     * @return Verification result
     */
    @PostMapping(value = "/verify-deadlock-resolution", produces = MediaType.APPLICATION_JSON)
    @Secured(resource = Commons.NACOS_CORE_CONTEXT + "/cross-cluster-config-risk", action = ActionTypes.WRITE,
            signType = SignType.CONSOLE, apiType = ApiType.CONSOLE_API)
    public Result<Boolean> verifyDeadlockResolution(
            @RequestParam String deadlockKey, @RequestParam List<String> resolutionPath) {
        return Result.success(crossClusterConfigRiskService.verifyDeadlockResolution(deadlockKey, resolutionPath));
    }
}