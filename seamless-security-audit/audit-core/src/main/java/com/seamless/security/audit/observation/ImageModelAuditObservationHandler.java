package com.seamless.security.audit.observation;

import io.micrometer.observation.Observation;
import org.springframework.ai.image.observation.ImageModelObservationContext;

/**
 * @author William Qin
 **/
public class ImageModelAuditObservationHandler implements AuditObservationHandler<ImageModelObservationContext> {

	@Override
	public void onStop(ImageModelObservationContext context) {

	}

	@Override
	public boolean supportsContext(Observation.Context context) {
		return context instanceof ImageModelObservationContext;
	}

}
