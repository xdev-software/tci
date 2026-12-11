/*
 * Copyright © 2024 XDEV Software (https://xdev.software)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package software.xdev.tci.db.persistence.eclipselink;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import org.eclipse.persistence.config.PersistenceUnitProperties;
import org.eclipse.persistence.jpa.PersistenceProvider;
import org.springframework.orm.jpa.persistenceunit.SpringPersistenceUnitInfo;

import software.xdev.tci.concurrent.LazyConstantSuppliers;
import software.xdev.tci.db.persistence.SpringEntityManagerControllerFactory;


public class EclipseLinkEntityManagerControllerFactory
	extends SpringEntityManagerControllerFactory<PersistenceProvider, EclipseLinkEntityManagerControllerFactory>
{
	protected static final List<String> DEFAULT_LOGGING_LOGGER_IMPLS = List.of(
		"org.eclipse.persistence.logging.slf4j.SLF4JLogger",
		"org.eclipse.persistence.logging.jul.JavaLog"
	);
	protected static final Supplier<String> DEFAULT_LOGGING_LOGGER_SUPPLIER = LazyConstantSuppliers.of(() ->
		DEFAULT_LOGGING_LOGGER_IMPLS.stream()
			.filter(EclipseLinkEntityManagerControllerFactory::isClassPresent)
			.findFirst()
			.orElse(null));
	
	protected static boolean isClassPresent(final String s)
	{
		try
		{
			Class.forName(s);
			return true;
		}
		catch(final ClassNotFoundException ignored)
		{
			return false;
		}
	}
	
	// Disabled (false) by default as it's not used by the default created SpringPersistenceUnitInfo anyway
	protected boolean weavingEnabled;
	protected String loggingLogger = DEFAULT_LOGGING_LOGGER_SUPPLIER.get();
	protected ClassLoader persistenceUnitInfoCl = this.getClass().getClassLoader();
	
	public EclipseLinkEntityManagerControllerFactory()
	{
	}
	
	public EclipseLinkEntityManagerControllerFactory(final Supplier<Set<String>> entityClassesFinder)
	{
		super(entityClassesFinder);
	}
	
	public EclipseLinkEntityManagerControllerFactory withWeavingEnabled(final boolean weavingEnabled)
	{
		this.weavingEnabled = weavingEnabled;
		return this;
	}
	
	public EclipseLinkEntityManagerControllerFactory withLoggingLogger(final String loggingLogger)
	{
		this.loggingLogger = loggingLogger;
		return this;
	}
	
	public EclipseLinkEntityManagerControllerFactory withPersistenceUnitInfoCl(final ClassLoader persistenceUnitInfoCl)
	{
		this.persistenceUnitInfoCl = persistenceUnitInfoCl;
		return this;
	}
	
	@Override
	protected SpringPersistenceUnitInfo instantiateSpringPersistenceUnitInfo()
	{
		return new SpringPersistenceUnitInfo(this.persistenceUnitInfoCl);
	}
	
	@Override
	protected SpringPersistenceUnitInfo createSpringPersistenceUnitInfo()
	{
		final SpringPersistenceUnitInfo spui = super.createSpringPersistenceUnitInfo();
		// Required otherwise createContainerEntityManagerFactoryImpl crashes
		spui.setPersistenceUnitRootUrl(this.getClass().getResource(""));
		return spui;
	}
	
	@Override
	protected Map<String, Object> buildProperties()
	{
		final Map<String, Object> properties = super.buildProperties();
		if(!this.weavingEnabled)
		{
			properties.put(PersistenceUnitProperties.WEAVING, false);
		}
		if(this.loggingLogger != null)
		{
			properties.put(PersistenceUnitProperties.LOGGING_LOGGER, this.loggingLogger);
		}
		return properties;
	}
	
	@Override
	protected PersistenceProvider createDefaultPersistenceProvider()
	{
		return new PersistenceProvider();
	}
}
