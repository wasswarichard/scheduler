{-# LANGUAGE DeriveGeneric #-}
module Main where

import GHC.Generics (Generic)
import Data.Aeson
import qualified Data.ByteString.Lazy.Char8 as BL
import System.Random

-- Domain models mirroring Java records

data Course = Course { id :: String, name :: String } deriving (Show, Generic)
instance FromJSON Course
instance ToJSON Course

data Lecture = Lecture { id :: String, courseId :: String, title :: String, enrollment :: Int } deriving (Show, Generic)
instance FromJSON Lecture
instance ToJSON Lecture

data Room = Room { id :: String, name :: String, capacity :: Int } deriving (Show, Generic)
instance FromJSON Room
instance ToJSON Room

data TimeSlot = TimeSlot { id :: String, day :: String, start :: String, end :: String } deriving (Show, Generic)
instance FromJSON TimeSlot
instance ToJSON TimeSlot

data SchedulingProblem = SchedulingProblem
  { courses :: [Course]
  , lectures :: [Lecture]
  , rooms :: [Room]
  , timeSlots :: [TimeSlot]
  } deriving (Show, Generic)
instance FromJSON SchedulingProblem
instance ToJSON SchedulingProblem

data Assignment = Assignment { lectureId :: String, roomId :: String, timeSlotId :: String } deriving (Show, Generic)
instance FromJSON Assignment
instance ToJSON Assignment

data Schedule = Schedule { assignments :: [Assignment], score :: Maybe Double } deriving (Show, Generic)
instance FromJSON Schedule
instance ToJSON Schedule

-- A tiny GA-like stub: randomly assign each lecture to first room and first timeslot (placeholder).
makeSchedule :: SchedulingProblem -> Schedule
makeSchedule p =
  let rId = case rooms p of
              (r:_) -> Main.id r
              [] -> "room-NA"
      tId = case timeSlots p of
              (t:_) -> Main.id t
              [] -> "timeslot-NA"
      asgs = [ Assignment (Main.id l) rId tId | l <- lectures p ]
  in Schedule asgs (Just 0.0)

main :: IO () = do
  input <- BL.getContents
  case eitherDecode input :: Either String SchedulingProblem of
    Left err -> BL.putStrLn (BL.pack ("{\"error\":\"" ++ err ++ "\"}"))
    Right problem -> BL.putStrLn (encode (makeSchedule problem))
