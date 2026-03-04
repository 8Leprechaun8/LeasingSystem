@org.hibernate.annotations.GenericGenerators({
        @org.hibernate.annotations.GenericGenerator(
                name = "ID_GENERATOR_LEASING_CONTRACT",
                strategy = "enhanced-sequence",
                parameters = {
                        @org.hibernate.annotations.Parameter(
                                name = "sequence_name",
                                value = "LEASING_CONTRACT_SEQUENCE"
                        ),
                        @org.hibernate.annotations.Parameter(
                                name = SequenceStyleGenerator.INITIAL_PARAM,
                                value = "1"
                        ),
                        @org.hibernate.annotations.Parameter(
                                name = SequenceStyleGenerator.INCREMENT_PARAM,
                                value = "1"
                        )
                }
        ),
        @org.hibernate.annotations.GenericGenerator(
                name = "ID_GENERATOR_CLIENT",
                strategy = "enhanced-sequence",
                parameters = {
                        @org.hibernate.annotations.Parameter(
                                name = "sequence_name",
                                value = "CLIENT_SEQUENCE"
                        ),
                        @org.hibernate.annotations.Parameter(
                                name = SequenceStyleGenerator.INITIAL_PARAM,
                                value = "1"
                        ),
                        @org.hibernate.annotations.Parameter(
                                name = SequenceStyleGenerator.INCREMENT_PARAM,
                                value = "1"
                        )
                }
        )
})
package ru.bell.entity;

import org.hibernate.id.enhanced.SequenceStyleGenerator;