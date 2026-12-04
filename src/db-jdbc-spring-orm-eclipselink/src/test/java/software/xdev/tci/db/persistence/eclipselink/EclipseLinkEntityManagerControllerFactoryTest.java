package software.xdev.tci.db.persistence.eclipselink;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


class EclipseLinkEntityManagerControllerFactoryTest
{
	@Test
	void checkDefaultLoggingImplsHaveClasses()
	{
		Assertions.assertAll(
			EclipseLinkEntityManagerControllerFactory.DEFAULT_LOGGING_LOGGER_IMPLS.stream()
				.map(s ->
					() -> Assertions.assertTrue(EclipseLinkEntityManagerControllerFactory.isClassPresent(s)))
		);
	}
	
	@Test
	void checkDefaultLoggingImplIsExpected()
	{
		Assertions.assertEquals(
			EclipseLinkEntityManagerControllerFactory.DEFAULT_LOGGING_LOGGER_IMPLS.getFirst(),
			EclipseLinkEntityManagerControllerFactory.DEFAULT_LOGGING_LOGGER_SUPPLIER.get()
		);
	}
}
