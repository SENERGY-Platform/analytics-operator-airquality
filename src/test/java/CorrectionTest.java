/*
 * Copyright 2026 InfAI (CC SES)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.infai.ses.senergy.models.DeviceMessageModel;
import org.infai.ses.senergy.models.MessageModel;
import org.infai.ses.senergy.operators.Config;
import org.infai.ses.senergy.operators.Helper;
import org.infai.ses.senergy.operators.Message;
import org.infai.ses.senergy.operators.OperatorInterface;
import org.infai.ses.senergy.testing.utils.JSONHelper;
import org.infai.ses.senergy.utils.ConfigProvider;
import org.junit.Assert;
import org.junit.Test;
import org.infai.ses.senergy.operators.airquality.AirQuality;

public class CorrectionTest {

    private static final String CONFIG = "{\"inputTopics\":[{\"Name\":\"test\",\"FilterType\":\"DeviceId\",\"FilterValue\":\"1\",\"Mappings\":[{\"Dest\":\"temp_inside\",\"Source\":\"value.reading.value\"}]}]}";

    /**
     * A correction sends nothing: neither a correction nor a deletion nor an analytics value.
     */
    @Test
    public void correctionIsIgnored() {
        Config config = new Config(CONFIG);
        ConfigProvider.setConfig(config);
        String topicName = config.getInputTopicsConfigs().get(0).getName();
        OperatorInterface operator = new AirQuality(config);
        for (String json : new String[]{
                "{\"device_id\":\"1\",\"value\":{\"reading\":{\"value\":5}},\"correction\":{\"previous\":{\"reading\":{\"value\":4}},\"source\":\"meter-extractor/jobs/1\"}}",
                "{\"device_id\":\"1\",\"value\":null,\"correction\":{\"source\":\"meter-extractor/jobs/1\"}}"}) {
            Message message = new Message();
            operator.configMessage(message);
            MessageModel model = new MessageModel();
            DeviceMessageModel deviceMessageModel = JSONHelper.getObjectFromJSONString(json, DeviceMessageModel.class);
            assert deviceMessageModel != null;
            model.putMessage(topicName, Helper.deviceToInputMessageModel(deviceMessageModel, topicName));
            message.setMessage(model);
            Assert.assertTrue(message.isCorrection());
            operator.correct(message);
            Assert.assertNull(message.getMessage().getOutputMessage().getCorrection());
            Assert.assertTrue(message.getMessage().getOutputMessage().getAnalytics().isEmpty());
        }
    }
}
