
document.addEventListener("DOMContentLoaded", function() {

	
	function getCsrfToken() {
	    const cookie = document.cookie
	        .split("; ")
	        .find(row => row.startsWith("XSRF-TOKEN="));

	    return cookie ? decodeURIComponent(cookie.split("=")[1]) : null;
	}
    let currentStudent = null;
    let pendingExam = null;

    let selectedMessage =
        document.getElementById("selectedMessage");


    // =================================
    // 1. LOGIN
    // =================================

    const loginForm =
        document.getElementById("loginForm");

    loginForm.addEventListener("submit", async function(event) {

        event.preventDefault();
		console.log("Sign In button clicked");

        const email = document.getElementById("email").value;
        const password = document.getElementById("password").value;
        const loginMessage = document.getElementById("loginMessage");

		try {
		    // First obtain CSRF token
		    await fetch("/csrf");

		    const csrfToken = getCsrfToken();

		    if (!csrfToken) {
		        throw new Error("Unable to obtain CSRF token. Please refresh the page.");
		    }

		    const response = await fetch("/students/student-login", {
                method: "POST",
				headers: {
				    "Content-Type": "application/json",
				    "X-XSRF-TOKEN": csrfToken
				},
                body: JSON.stringify({
                    email: email,
                    password: password
                })
            });

            if (!response.ok) {
                throw new Error("Invalid email or password!");
            }

            currentStudent = await response.json();
			sessionStorage.setItem("currentStudent", JSON.stringify(currentStudent));
			if (currentStudent.role !== "STUDENT") {
			    throw new Error("Admin credentials cannot be used in Student Login. Please use Admin Login.");
			}
			// Obtain a fresh CSRF token after login
			await fetch("/csrf");
			console.log("Logged-in student:", currentStudent.id);

            document.getElementById("loginPage").style.display = "none";
            document.getElementById("subjectPage").style.display = "block";

            document.getElementById("welcomeMessage").textContent =
                "Welcome, " + currentStudent.name + "!";

            loginMessage.textContent = "";

            loadSubjects();

        } catch (error) {

            loginMessage.textContent = error.message;

            console.log("Login error:", error);

        }

    });
	
	// Show Registration Page
	document.getElementById("showRegisterBtn").addEventListener("click", function(event) {
	    event.preventDefault();

	    document.getElementById("loginPage").style.display = "none";
	    document.getElementById("registerPage").style.display = "block";
	});

	// Return to Login Page
	document.getElementById("showLoginBtn").addEventListener("click", function(event) {
	    event.preventDefault();

	    document.getElementById("registerPage").style.display = "none";
	    document.getElementById("loginPage").style.display = "block";
	});

	// Student Registration
	document.getElementById("registerForm").addEventListener("submit", async function(event) {

	    event.preventDefault();

	    const name = document.getElementById("registerName").value;
	    const email = document.getElementById("registerEmail").value;
	    const password = document.getElementById("registerPassword").value;
	    const registerMessage = document.getElementById("registerMessage");

	    try {
	        await fetch("/csrf");

	        const csrfToken = getCsrfToken();

	        if (!csrfToken) {
	            throw new Error("Unable to obtain CSRF token.");
	        }

	        const response = await fetch("/students/register", {
	            method: "POST",
	            headers: {
	                "Content-Type": "application/json",
	                "X-XSRF-TOKEN": csrfToken
	            },
	            body: JSON.stringify({
	                name: name,
	                email: email,
	                password: password
	            })
	        });

	        const message = await response.text();

	        if (!response.ok) {
	            throw new Error(message || "Registration failed.");
	        }

	        registerMessage.style.color = "green";
	        registerMessage.textContent = "Registration successful! You can now sign in.";

	        document.getElementById("registerForm").reset();

	    } catch (error) {
	        registerMessage.style.color = "red";
	        registerMessage.textContent = error.message;

	        console.log("Registration error:", error);
	    }
	});
	
	
	// MY EXAM HISTORY BUTTON

	// MY EXAM HISTORY BUTTON
	document.getElementById("viewHistoryBtn").addEventListener("click", function () {

	    if (!currentStudent) {
	        alert("Please log in first.");
	        return;
	    }

	    window.location.href = "/exam-history.html";

	});
    // =================================
    // 2. LOAD SUBJECTS
    // =================================


	async function loadSubjects() {
	    try {
	        let response = await fetch("/api/subjects");

	        if (!response.ok) {
	            throw new Error("Failed to fetch subjects");
	        }

	        let subjects = await response.json();

	        let container = document.getElementById("subjectsContainer");
	        container.innerHTML = "";

	        subjects.forEach(subject => {

	            // Create subject card
	            let card = document.createElement("div");
	            card.classList.add("subject-card");

	            // Subject icon
	            let icon = document.createElement("div");
	            icon.classList.add("subject-icon");
	            icon.textContent = "📚";

	            // Subject name
	            let heading = document.createElement("h3");
	            heading.textContent = subject.name;

	            // Subject description
	            let description = document.createElement("p");
	            description.textContent = "Test your knowledge in " + subject.name;

	            // Select button
	            let button = document.createElement("button");
	            button.textContent = "Select Subject →";
	            button.classList.add("subject-button");

	            button.addEventListener("click", async function() {
	                try {
	                    selectedMessage.textContent =
	                        "Selected Subject: " + subject.name;

	                    // Get available exams
	                    let examsResponse = await fetch("/exams");

	                    if (!examsResponse.ok) {
	                        throw new Error("Unable to fetch exams");
	                    }

	                    let exams = await examsResponse.json();

	                    // Find exam for selected subject
	                    pendingExam = exams.find(
	                        exam => exam.subject.id === subject.id
	                    );

	                    if (!pendingExam) {
	                        selectedMessage.textContent =
	                            "No exam available for " + subject.name;
	                        return;
	                    }

	                    // Show Terms and Conditions
	                    document.getElementById("subjectPage").style.display =
	                        "none";

	                    document.getElementById("termsPage").style.display =
	                        "block";

	                } catch (error) {
	                    console.log("Error selecting exam:", error);

	                    selectedMessage.textContent =
	                        "Unable to select exam: " + error.message;
	                }
	            });

	            // Add elements to card
	            card.appendChild(icon);
	            card.appendChild(heading);
	            card.appendChild(description);
	            card.appendChild(button);

	            container.appendChild(card);
	        });

	    } catch (error) {
	        console.log("Error loading subjects:", error);
	    }
	}



    // =================================
    // 3. TERMS AND CONDITIONS
    // =================================

    const agreeTerms =
        document.getElementById("agreeTerms");

    const continueButton =
        document.getElementById("continueToExam");

    agreeTerms.addEventListener("change", function() {

        continueButton.disabled = !agreeTerms.checked;

    });


    // =================================
    // 4. START EXAM AFTER AGREEMENT
    // =================================

    continueButton.addEventListener("click", async function() {

        if (!agreeTerms.checked) {
            alert("Please agree to the Terms and Conditions.");
            return;
        }

        if (!pendingExam) {
            alert("Please select a valid exam.");
            return;
        }

        
        try {

            continueButton.disabled = true;

			console.log("Starting exam:", pendingExam.id);

			const csrfToken = getCsrfToken();

			if (!csrfToken) {
			    throw new Error("CSRF token unavailable. Please refresh the page.");
			}

			let examResponse = await fetch(
			    `/exam-attempts/start?examId=${pendingExam.id}`,
			    {
			        method: "POST",
			        headers: {
			            "X-XSRF-TOKEN": csrfToken
			        },
			        credentials: "same-origin"
			    }
			);

            if (!examResponse.ok) {
                throw new Error(await examResponse.text());
            }

            let examData = await examResponse.json();

			document.getElementById("termsPage").style.display = "none";

			document.getElementById("subjectPage").style.display = "block";

			// Hide subject selection
			document.getElementById("subjectSelectionSection").style.display = "none";

			// Display exam
			displayQuestions(examData);

        } catch (error) {

            console.log("Error starting exam:", error);

            alert("Unable to start exam: " + error.message);

            continueButton.disabled = false;

        }

    });


    // =================================
    // 5. DISPLAY EXAM QUESTIONS
    // =================================

    function displayQuestions(examData) 
	{
		
		
        let examContainer =
            document.getElementById("examContainer");
			examContainer.style.display = "block";
			
			// Store camera stream so submitExam() can access it
			let cameraStream = null;
			let audioStream = null;
			let audioContext = null;
			let analyser = null;
			let audioMonitoringActive = false;
			let audioAnimationFrame = null;
			let loudSoundStartTime = null;

        examContainer.innerHTML = "";
		// Display exam timer
		let timerDisplay = document.createElement("h3");
		timerDisplay.id = "examTimer";
		timerDisplay.textContent = "Time Remaining: Loading...";
		examContainer.appendChild(timerDisplay);
		
		// Create camera preview
		let cameraContainer = document.createElement("div");
		cameraContainer.id = "cameraContainer";

		let cameraVideo = document.createElement("video");
		cameraVideo.id = "cameraVideo";

		cameraVideo.autoplay = true;
		cameraVideo.muted = true;
		cameraVideo.playsInline = true;

		cameraContainer.appendChild(cameraVideo);
		examContainer.appendChild(cameraContainer);
		
		// Get the exam deadline from backend
		let deadlineTime = new Date(examData.deadlineTime).getTime();
		
		// Track whether the exam time has expired
		let isTimeUp = false;
			
		// =================================
		// EXAM MONITORING
		// =================================

		let warningCount = 0;
		let monitoringActive = true;
		let lastWarningTime = 0;

		// Warning message area
		let warningBox = document.createElement("div");

		warningBox.id = "examWarningBox";
		warningBox.style.display = "none";
		warningBox.style.padding = "12px";
		warningBox.style.margin = "12px 0";
		warningBox.style.backgroundColor = "#fff3cd";
		warningBox.style.color = "#856404";
		warningBox.style.border = "1px solid #ffc107";
		warningBox.style.borderRadius = "8px";
		warningBox.style.fontWeight = "600";

		// Display warning
		function showExamWarning(message) {

		    if (!monitoringActive || isSubmitting || isTimeUp) return;

		    const now = Date.now();

		    // Prevent duplicate warnings within 2 seconds
		    if (now - lastWarningTime < 2000) return;

		    lastWarningTime = now;
		    warningCount++;

		    warningBox.style.display = "block";

		    warningBox.textContent =
		        "⚠ Warning " + warningCount + "/10: " + message;

		    console.warn("Exam warning:", message);

		    // Automatically submit after 10 warnings
		    if (warningCount > 10) {

		        monitoringActive = false;

		       submitExam();
		    }
		}
		// Detect tab switching
		function handleVisibilityChange() {

		    if (document.hidden) {
		        showExamWarning(
		            "You switched away from the examination tab. Please return to your exam."
		        );
		    }
		}

		// Detect leaving the browser window
		function handleWindowBlur() {

		    showExamWarning(
		        "You left the examination window. Please return to your exam."
		    );
		}

		document.addEventListener(
		    "visibilitychange",
		    handleVisibilityChange
		);

		window.addEventListener(
		    "blur",
		    handleWindowBlur
		);
		
		
		// Start countdown
		let timerInterval = setInterval(function() {

		    let currentTime = new Date().getTime();

		    let remainingTime = deadlineTime - currentTime;

			if (remainingTime <= 0) {
			    clearInterval(timerInterval);
			    isTimeUp = true;

			    timerDisplay.textContent = "Time's up!";

			    // Stop camera immediately
			    if (cameraStream) {
			        cameraStream.getTracks().forEach(track => track.stop());
			        cameraVideo.srcObject = null;
			        cameraContainer.style.display = "none";
					console.log("Camera stopped successfully");
			    }

			    submitExam();
			    return;
			}

		    let minutes = Math.floor(remainingTime / (1000 * 60));
		    let seconds = Math.floor((remainingTime % (1000 * 60)) / 1000);

		    timerDisplay.textContent =
		        "Time Remaining: " +
		        String(minutes).padStart(2, "0") + ":" +
		        String(seconds).padStart(2, "0");

		}, 1000);
		
        if (!examData.questions || examData.questions.length === 0) {
            examContainer.textContent = "No questions available.";
            return;
        }

        // Store selected answers
        let answers = {};

        // Current question position
        let currentQuestionIndex = 0;


        // ---------------------------------
        // DISPLAY CURRENT QUESTION
        // ---------------------------------

		function showQuestion() {
		    examContainer.innerHTML = "";

		    // Display timer again after clearing the container
		    examContainer.appendChild(timerDisplay);
		  
			examContainer.appendChild(cameraContainer);
			// Start webcam
			
			
			examContainer.appendChild(warningBox);
			
		    // Question heading
            let question =
                examData.questions[currentQuestionIndex];


            // Question heading
            let questionHeading = document.createElement("h3");

            questionHeading.textContent =
                "Question " + (currentQuestionIndex + 1) +
                " of " + examData.questions.length;

            examContainer.appendChild(questionHeading);


            // Question text
            let questionText = document.createElement("h2");

            questionText.textContent = question.question;

            examContainer.appendChild(questionText);


            // Display four options
            ["A", "B", "C", "D"].forEach(option => {

                let label = document.createElement("label");

                let radio = document.createElement("input");

                radio.type = "radio";
                radio.name = "question-" + question.id;
                radio.value = option;

                // Restore previously selected answer
                if (answers[question.id] === option) {
                    radio.checked = true;
                }

                // Store selected answer

				// Store and save selected answer
				radio.addEventListener("change", async function() {

				    answers[question.id] = option;

				    try {
				        let response = await fetch(
				            `/exam-attempts/${examData.attemptId}/answers`,
				            {
				                method: "PUT",
								headers: {
								    "Content-Type": "application/json",
								    "X-XSRF-TOKEN": getCsrfToken()
								},
				                body: JSON.stringify({
				                    answers: [
				                        {
				                            questionId: Number(question.id),
				                            selectedAnswer: option
				                        }
				                    ]
				                })
				            }
				        );

				        if (!response.ok) {
				            throw new Error("Failed to save answer");
				        }

				        console.log("Answer saved successfully:", question.id);

				    } catch (error) {
				        console.error("Answer saving failed:", error);
				        alert("Your answer could not be saved. Please check your connection.");
				    }
				});


                label.appendChild(radio);

                label.appendChild(
                    document.createTextNode(
                        " " + question["option" + option]
                    )
                );

                examContainer.appendChild(label);

                examContainer.appendChild(
                    document.createElement("br")
                );

            });


            // Navigation buttons
			let buttonContainer = document.createElement("div");
			buttonContainer.classList.add("question-navigation");

			// Previous button
			if (currentQuestionIndex > 0) {

			    let previousButton =
			        document.createElement("button");

			    previousButton.textContent = "Previous";

			    previousButton.classList.add("previous-button");

			    previousButton.addEventListener("click", function() {
			        currentQuestionIndex--;
			        showQuestion();
			    });

			    buttonContainer.appendChild(previousButton);
			}

            // Next button
            if (currentQuestionIndex < examData.questions.length - 1) {

                let nextButton =
                    document.createElement("button");

                nextButton.textContent = "Next";
				
				nextButton.classList.add("next-button");

                nextButton.addEventListener("click", function() {

                    currentQuestionIndex++;

                    showQuestion();

                });

                buttonContainer.appendChild(nextButton);

            } else {

                // Submit button on last question
                let submitButton =
                    document.createElement("button");

                submitButton.textContent = "Submit Exam";

				submitButton.classList.add("next-button");

                submitButton.addEventListener("click", submitExam);

                buttonContainer.appendChild(submitButton);

            }

            examContainer.appendChild(buttonContainer);

        }

		async function startCamera() {
			
			async function startAudioMonitoring() {
			    try {
			        audioStream = await navigator.mediaDevices.getUserMedia({
			            audio: true
			        });

			        audioContext = new AudioContext();
			        analyser = audioContext.createAnalyser();

			        const microphoneSource =
			            audioContext.createMediaStreamSource(audioStream);

			        microphoneSource.connect(analyser);

			        analyser.fftSize = 2048;

			        audioMonitoringActive = true;

			        console.log("Audio monitoring started successfully");

			    } catch (error) {
			        console.error("Microphone access failed:", error);
			        console.warn("Audio monitoring could not start.");
			    }
			}
			
			function detectAudioActivity() {

			    if (!audioMonitoringActive || !monitoringActive) {
			        return;
			    }

			    const audioData = new Uint8Array(analyser.fftSize);

			    analyser.getByteTimeDomainData(audioData);

			    let sum = 0;

			    for (let i = 0; i < audioData.length; i++) {
			        const normalized = (audioData[i] - 128) / 128;
			        sum += normalized * normalized;
			    }

			    const volume = Math.sqrt(sum / audioData.length);
				console.log("Microphone volume:", volume);
			    if (volume > 0.010) {

			        if (!loudSoundStartTime) {
			            loudSoundStartTime = Date.now();
			        }

			        if (Date.now() - loudSoundStartTime >= 2000) {

			            showExamWarning(
			                "Sound activity detected near your microphone."
			            );

			            loudSoundStartTime = Date.now();
			        }

			    } else {
			        loudSoundStartTime = null;
			    }

			    audioAnimationFrame = requestAnimationFrame(detectAudioActivity);
			}
			
			// MediaPipe Face Landmarker
			let faceLandmarker = null;

			async function initializeFaceLandmarker() {
			    try {
			        const { FaceLandmarker, FilesetResolver } =
			            await import("https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.32");

			        const vision = await FilesetResolver.forVisionTasks(
			            "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.32/wasm"
			        );

			        faceLandmarker = await FaceLandmarker.createFromOptions(vision, {
			            baseOptions: {
			                modelAssetPath:
			                    "https://storage.googleapis.com/mediapipe-models/face_landmarker/face_landmarker/float16/1/face_landmarker.task"
			            },
			            runningMode: "VIDEO",
			            numFaces: 1
			        });

			        console.log("MediaPipe Face Landmarker loaded successfully!");

			    } catch (error) {
			        console.error("MediaPipe initialization failed:", error);
			    }
			}
			
					    try {
							cameraStream = await navigator.mediaDevices.getUserMedia({
							    video: true,
							    audio: false
							});

							cameraVideo.srcObject = cameraStream;

							await cameraVideo.play();

							await initializeFaceLandmarker();

							console.log("Camera started successfully");
							
							await startAudioMonitoring();

							if (audioMonitoringActive) {
							    detectAudioActivity();
							}
							
							// Start Face Detection
							function detectHeadMovement() {

							    if (!faceLandmarker || !monitoringActive) {
							        return;
							    }

							    if (cameraVideo.readyState >= 2) {

							        const results = faceLandmarker.detectForVideo(
							            cameraVideo,
							            performance.now()
							        );

							        if (results.faceLandmarks && results.faceLandmarks.length > 0) {

							            const landmarks = results.faceLandmarks[0];

							            const nose = landmarks[1];
							            const leftEye = landmarks[33];
							            const rightEye = landmarks[263];

							            const eyeCenterX = (leftEye.x + rightEye.x) / 2;
							            const eyeDistance = Math.abs(rightEye.x - leftEye.x);

							            const headTurn = Math.abs(nose.x - eyeCenterX) / eyeDistance;

							            if (headTurn > 0.25) {
							                showExamWarning(
							                    "Please keep your face directed toward the screen."
							                );
							            }
							        }
							    }

							    requestAnimationFrame(detectHeadMovement);
							}

							detectHeadMovement();

					    } catch (error) {
					        console.error("Camera access failed:", error);
					        alert("Please allow camera access to attend the exam.");
					    }
					}

					startCamera();
					showQuestion();
        // ---------------------------------
        // SUBMIT EXAM
        // ---------------------------------
		let isSubmitting = false;
        async function submitExam() {
			if (isSubmitting) {
			    return;
			}

			isSubmitting = true;
			
			monitoringActive = false;
			
			// Stop audio monitoring
			audioMonitoringActive = false;

			if (audioAnimationFrame) {
			    cancelAnimationFrame(audioAnimationFrame);
			}

			if (audioStream) {
			    audioStream.getTracks().forEach(track => track.stop());
			}

			if (audioContext && audioContext.state !== "closed") {
			    audioContext.close();
			}
			
			document.removeEventListener(
			    "visibilitychange",
			    handleVisibilityChange
			);

			window.removeEventListener(
			    "blur",
			    handleWindowBlur
			);
			
			console.log("Submit button clicked");
			console.log("Camera stream:", cameraStream);
			console.log("Camera tracks:", cameraStream ? cameraStream.getTracks() : "No stream");
			
			// Stop camera immediately when Submit Exam is clicked
			if (cameraStream) {
			    cameraStream.getTracks().forEach(track => track.stop());
			    cameraVideo.srcObject = null;
			    cameraContainer.style.display = "none";
			}
			
            try {

                let answerList = Object.keys(answers).map(questionId => ({

                    questionId: Number(questionId),

                    selectedAnswer: answers[questionId]

                }));


                // Save answers
				// Save answers only if the student submits before time expires
				if (!isTimeUp) {

				    let saveResponse = await fetch(
				        `/exam-attempts/${examData.attemptId}/answers`,
				        {
				            method: "PUT",
							headers: {
							    "Content-Type": "application/json",
							    "X-XSRF-TOKEN": getCsrfToken()
							},
				            body: JSON.stringify({
				                answers: answerList
				            })
				        }
				    );

				    if (!saveResponse.ok) {
				        throw new Error(await saveResponse.text());
				    }
				}    
				// Stop camera after successful exam submission
				if (cameraStream) {
				    cameraStream.getTracks().forEach(track => {
				        track.stop();
				    });

				    cameraVideo.srcObject = null;
				    cameraContainer.style.display = "none";

				    console.log("Camera stopped successfully");
				}

                // Submit exam
				const csrfToken = getCsrfToken();

				if (!csrfToken) {
				    throw new Error("CSRF token unavailable. Please refresh the page.");
				}

				let submitResponse = await fetch(
				    `/exam-attempts/${examData.attemptId}/submit`,
				    {
				        method: "PUT",
				        headers: {
				            "X-XSRF-TOKEN": csrfToken
				        }
				    }
				);

                if (!submitResponse.ok) {
                    throw new Error(await submitResponse.text());
                }

                let result = await submitResponse.text();


                // Display result
				// Display result
				examContainer.innerHTML = "";

				let resultCard = document.createElement("div");
				resultCard.classList.add("result-page");

				// Green circular tick mark
				let successIcon = document.createElement("div");
				successIcon.classList.add("success-icon");
				successIcon.textContent = "✓";

				// Thank-you message
				let thankYou = document.createElement("h2");
				thankYou.classList.add("thank-you-message");
				thankYou.textContent =
				    "Thank You for Attending the Exam!";

				// Result heading
				let resultHeading = document.createElement("h3");
				resultHeading.textContent = "Your Exam Result";

				// Result message
				let resultMessage = document.createElement("p");
				resultMessage.textContent = result;

				// Add everything to the result card
				resultCard.appendChild(successIcon);
				resultCard.appendChild(thankYou);
				resultCard.appendChild(resultHeading);
				resultCard.appendChild(resultMessage);

				examContainer.appendChild(resultCard);
            } catch (error) {

                console.log("Error submitting exam:", error);

                alert("Unable to submit exam: " + error.message);

            }
			}

        }
		

		// STUDENT LOGOUT
		    // STUDENT LOGOUT
		    document.getElementById("logoutBtn").addEventListener("click", async function () {
		        try {
					const csrfToken = getCsrfToken();

					if (!csrfToken) {
					    throw new Error("CSRF token unavailable. Please refresh the page.");
					}

					const response = await fetch("/students/logout", {
					    method: "POST",
					    headers: {
					        "X-XSRF-TOKEN": csrfToken
					    },
					    credentials: "include"
					});

					if (response.ok) {

					    alert("Logged out successfully!");

					    // Clear logged-in student details
					    currentStudent = null;
					    sessionStorage.removeItem("currentStudent");

					    // Redirect to common Welcome Page
					    window.location.href = "/welcome.html";

					}
					else {
					    const errorMessage = await response.text();

					    console.error("Logout failed. Status:", response.status);
					    console.error("Logout response:", errorMessage);

					    alert("Logout failed. Status: " + response.status);
					}
		        } catch (error) {
		            console.error("Logout error:", error);
		            alert("Unable to connect to the server.");
		        }
		    });

		}); // Closes DOMContentLoaded

